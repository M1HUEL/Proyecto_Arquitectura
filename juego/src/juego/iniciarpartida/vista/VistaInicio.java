package juego.iniciarpartida.vista;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import juego.iniciarpartida.controlador.ControladorInicio;
import juego.iniciarpartida.modelo.IModeloInicio;
import juego.iniciarpartida.modelo.TipoMensajeInicio;
import juego.iniciarpartida.observador.IObservadorInicio;
import juego.iniciarpartida.modelo.Jugador;

public class VistaInicio extends JFrame implements IObservadorInicio {

  private final ControladorInicio controlador;
  private final PanelTableros panelTableros;
  private final PanelInformacion panelInformacion;

  private TipoMensajeInicio tipoMensajeAvisado = TipoMensajeInicio.NINGUNO;

  public VistaInicio(IModeloInicio modelo, ControladorInicio controlador,
    Jugador jugadorLocal) {
    this.controlador = controlador;

    setTitle("Lotería - Elegir tablero - " + jugadorLocal.obtenerNombre());
    setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    setLayout(new BorderLayout());

    this.panelTableros = new PanelTableros(modelo, controlador);
    add(new JScrollPane(this.panelTableros), BorderLayout.CENTER);

    JPanel lateral = new JPanel(new BorderLayout());
    this.panelInformacion = new PanelInformacion(modelo, controlador, this::mostrarMensajeConfirmarSalida);
    lateral.add(this.panelInformacion, BorderLayout.NORTH);
    add(lateral, BorderLayout.EAST);

    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent evento) {
        mostrarMensajeConfirmarSalida();
      }
    });

    setSize(1100, 750);
    setLocationByPlatform(true);
    setVisible(true);
  }

  @Override
  public void actualizarVista(IModeloInicio modelo) {
    this.panelTableros.actualizar(modelo);
    this.panelInformacion.actualizar(modelo);

    TipoMensajeInicio tipoMensaje = modelo.obtenerTipoMensaje();
    if (tipoMensaje == this.tipoMensajeAvisado) {
      return;
    }
    this.tipoMensajeAvisado = tipoMensaje;

    switch (tipoMensaje) {
      case TABLERO_INVALIDO ->
        mostrarMensajeTableroInvalido();
      case JUGADOR_SALIO ->
        mostrarMensajeJugadorSalio(modelo.obtenerJugadorMensaje());
      case PARTIDA_CANCELADA -> {
        mostrarMensajePartidaCancelada();
        dispose();
      }
      case PARTIDA_INICIADA ->
        dispose();
      default -> {
        // ...
      }
    }
  }

  private void mostrarMensajeConfirmarSalida() {
    int respuesta = JOptionPane.showConfirmDialog(this,
      "¿Querés salir de la partida?", "Confirmar salida", JOptionPane.YES_NO_OPTION);
    if (respuesta == JOptionPane.YES_OPTION) {
      this.controlador.seleccionarSalir();
    }
  }

  private void mostrarMensajeTableroInvalido() {
    JOptionPane.showMessageDialog(this,
      "cuando latarjeta que selecionaste es invalida, ya sea porque la eligio otra persona, o por x razon",
      "Selección inválida", JOptionPane.ERROR_MESSAGE);
  }

  private void mostrarMensajeJugadorSalio(Jugador jugador) {
    String nombre = jugador == null ? "Un jugador" : jugador.obtenerNombre();
    JOptionPane.showMessageDialog(this, nombre + " salió de la partida",
      "Jugador salió", JOptionPane.INFORMATION_MESSAGE);
  }

  private void mostrarMensajePartidaCancelada() {
    JOptionPane.showMessageDialog(this,
      "La partida se canceló. Se cerrará esta ventana",
      "Partida cancelada", JOptionPane.WARNING_MESSAGE);
  }
}

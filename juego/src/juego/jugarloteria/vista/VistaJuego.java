package juego.jugarloteria.vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import juego.jugarloteria.controlador.ControladorJuego;
import juego.jugarloteria.modelo.Carta;
import juego.jugarloteria.modelo.IModelo;
import juego.jugarloteria.modelo.Jugador;
import juego.jugarloteria.modelo.Patron;
import juego.jugarloteria.modelo.TipoMensaje;
import juego.jugarloteria.observador.IObservador;

public class VistaJuego extends JFrame implements IObservador {

  private final Jugador jugador;
  private final List<PanelJugador> panelesJugadores = new ArrayList<>();
  private final PanelAcciones panelAcciones;
  private TipoMensaje tipoMensajeAvisado = TipoMensaje.NINGUNO;

  public VistaJuego(IModelo modelo, ControladorJuego controlador, Jugador jugador) {
    this.jugador = jugador;

    setTitle("Lotería - " + jugador.obtenerNombre());
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    JPanel panelJugadores = new JPanel(new GridLayout(1, modelo.obtenerJugadores().size()));
    panelJugadores.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    for (int i = 0; i < modelo.obtenerJugadores().size(); i++) {
      Jugador jugadorDelTablero = modelo.obtenerJugadores().get(i);
      PanelJugador panel = new PanelJugador(jugadorDelTablero, controlador, jugadorDelTablero == this.jugador);
      this.panelesJugadores.add(panel);
      panelJugadores.add(panel);
    }
    add(panelJugadores, BorderLayout.CENTER);

    panelAcciones = new PanelAcciones(controlador, jugador, modelo.obtenerJugadores());
    add(panelAcciones, BorderLayout.EAST);

    setSize(1300, 750);
    setLocationByPlatform(true);
    setVisible(true);
  }

  @Override
  public void actualizarVista(IModelo modelo) {
    for (int i = 0; i < this.panelesJugadores.size(); i++) {
      boolean esPropio = modelo.obtenerJugadores().get(i) == this.jugador;
      Carta cartaGritada = esPropio ? modelo.obtenerCartaActual() : null;
      this.panelesJugadores.get(i).actualizar(cartaGritada);
    }
    panelAcciones.actualizar(modelo);
    TipoMensaje tipoMensaje = modelo.obtenerTipoMensaje();
    Jugador jugadorMensaje = modelo.obtenerJugadorMensaje();
    boolean mensajePropio = jugadorMensaje == null || jugadorMensaje == this.jugador;
    if (tipoMensaje != tipoMensajeAvisado && mensajePropio) {
      tipoMensajeAvisado = tipoMensaje;
      switch (tipoMensaje) {
        case SIN_CARTA_LLENA ->
          mostrarMensajeSinCartaLlena();
        case TABLERO_INCOMPLETO ->
          mostrarMensajeTableroIncompleto();
        case CASILLA_INVALIDA ->
          mostrarMensajeCasillaInvalido();
        case PATRON_VALIDO ->
          mostrarMensajePatronValido(modelo.obtenerPatronSeleccionado());
        case PATRON_INVALIDO ->
          mostrarMensajePatronInvalido();
        case PATRON_DUPLICADO ->
          mostrarMensajePatronDuplicado();
        case VICTORIA, FIN_CARTAS ->
          new DialogoGanador(this, tipoMensaje, modelo.obtenerGanador(), modelo.obtenerJugadores()).mostrarDialogo();
        case VICTORIA_INVALIDA ->
          mostrarMensajeVictoriaInvalido();
        default -> {
          // ...
        }
      }
    }
  }

  public void mostrarMensajeSinCartaLlena() {
    JOptionPane.showMessageDialog(this, "Primero se debe seleccionar el patrón Carta Llena", "Sin Carta Llena", JOptionPane.WARNING_MESSAGE);
  }

  public void mostrarMensajeTableroIncompleto() {
    JOptionPane.showMessageDialog(this, "El tablero debe estar lleno para cantar victoria", "Tablero incompleto", JOptionPane.WARNING_MESSAGE);
  }

  public void mostrarMensajePatronValido(Patron patron) {
    String nombre = patron == null ? "" : patron.obtenerNombre();
    JOptionPane.showMessageDialog(this, "El patrón " + nombre + " fue seleccionado correctamente, +5 puntos", "Patrón válido", JOptionPane.INFORMATION_MESSAGE);
  }

  public void mostrarMensajePatronInvalido() {
    JOptionPane.showMessageDialog(this, "El patrón no es válido", "Patrón inválido", JOptionPane.ERROR_MESSAGE);
  }

  public void mostrarMensajePatronDuplicado() {
    JOptionPane.showMessageDialog(this, "El patrón ya fue registrado", "Patrón duplicado", JOptionPane.WARNING_MESSAGE);
  }

  public void mostrarMensajeVictoriaInvalido() {
    JOptionPane.showMessageDialog(this, "No se puede cantar victoria", "Victoria inválida", JOptionPane.WARNING_MESSAGE);
  }

  public void mostrarMensajeCasillaInvalido() {
    JOptionPane.showMessageDialog(this, "La casilla no se puede seleccionar", "Casilla inválida", JOptionPane.ERROR_MESSAGE);
  }
}

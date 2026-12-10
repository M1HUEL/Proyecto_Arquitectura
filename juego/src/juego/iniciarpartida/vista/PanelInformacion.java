package juego.iniciarpartida.vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import juego.iniciarpartida.controlador.ControladorInicio;
import juego.iniciarpartida.modelo.EstadoJugadorInicio;
import juego.iniciarpartida.modelo.IModeloInicio;
import juego.iniciarpartida.modelo.Jugador;

public class PanelInformacion extends JPanel {

  private final ControladorInicio controlador;
  private final Runnable alSalir;
  private final JPanel lista = new JPanel(new GridLayout(0, 1, 4, 4));
  private final Map<String, JLabel> etiquetas = new LinkedHashMap<>();
  private final JButton botonListo = new JButton("Listo");
  private final JButton botonSalir = new JButton("Salir");

  public PanelInformacion(IModeloInicio modelo, ControladorInicio controlador, Runnable alSalir) {
    if (controlador == null) {
      throw new IllegalArgumentException("El controlador no puede ser nulo");
    }
    if (alSalir == null) {
      throw new IllegalArgumentException("La acción de salir no puede ser nula");
    }
    this.controlador = controlador;
    this.alSalir = alSalir;

    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createTitledBorder("Jugadores"));
    add(lista, BorderLayout.CENTER);

    JPanel acciones = new JPanel(new GridLayout(0, 1, 4, 4));
    this.botonListo.addActionListener(evento -> this.seleccionarListo());
    this.botonSalir.addActionListener(evento -> this.seleccionarSalir());
    acciones.add(this.botonListo);
    acciones.add(this.botonSalir);
    add(acciones, BorderLayout.SOUTH);

    this.actualizar(modelo);
  }

  public void actualizar(IModeloInicio modelo) {
    this.lista.removeAll();
    this.etiquetas.clear();

    String idLocal = modelo.obtenerJugadorLocal().obtenerNombre();
    for (Jugador jugador : modelo.obtenerJugadores()) {
      JLabel etiqueta = new JLabel();
      this.etiquetas.put(jugador.obtenerNombre(), etiqueta);
      this.lista.add(etiqueta);
    }

    for (Jugador jugador : modelo.obtenerJugadores()) {
      JLabel etiqueta = this.etiquetas.get(jugador.obtenerNombre());
      EstadoJugadorInicio estado = modelo.obtenerEstado(jugador.obtenerNombre());
      String nombre = jugador.obtenerNombre().equals(idLocal)
        ? "Tú"
        : jugador.obtenerNombre();
      etiqueta.setText(nombre + ": "
        + (estado == EstadoJugadorInicio.LISTO ? "listo" : "eligiendo tablero"));
    }

    this.botonListo.setEnabled(
      modelo.obtenerEstadoPartida() == juego.iniciarpartida.modelo.EstadoPartidaInicio.SELECCION
      && !modelo.estaListo(idLocal));
    this.lista.revalidate();
    this.lista.repaint();
  }

  public void seleccionarListo() {
    this.controlador.seleccionarListo();
  }

  public void seleccionarSalir() {
    this.alSalir.run();
  }
}

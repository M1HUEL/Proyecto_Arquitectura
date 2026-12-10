package juego.iniciarpartida.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import juego.iniciarpartida.controlador.ControladorInicio;
import juego.iniciarpartida.modelo.IModeloInicio;
import juego.iniciarpartida.modelo.Carta;
import juego.iniciarpartida.modelo.Jugador;

public class PanelTableros extends JPanel {

  private final ControladorInicio controlador;
  private final JPanel contenedor = new JPanel(new GridLayout(0, 2, 10, 10));
  private final List<JButton> botones = new ArrayList<>();

  private int cantidadTableros = -1;

  public PanelTableros(IModeloInicio modelo, ControladorInicio controlador) {
    this.controlador = controlador;
    setLayout(new BorderLayout());
    add(contenedor, BorderLayout.CENTER);
    this.actualizar(modelo);
  }

  public void actualizar(IModeloInicio modelo) {
    List<Carta[][]> tableros = modelo.obtenerTableros();
    if (tableros.size() != this.cantidadTableros) {
      this.contenedor.removeAll();
      this.botones.clear();
      for (int indice = 0; indice < tableros.size(); indice++) {
        final int seleccionado = indice;
        JPanel tarjeta = new JPanel(new BorderLayout(4, 4));
        tarjeta.setBorder(BorderFactory.createTitledBorder("Tablero " + (indice + 1)));

        JButton elegir = new JButton("Elegir tablero " + (indice + 1));
        elegir.addActionListener(evento -> this.seleccionarTablero(seleccionado));
        tarjeta.add(elegir, BorderLayout.NORTH);
        this.botones.add(elegir);

        JPanel vista = new JPanel(new GridLayout(4, 4, 2, 2));
        for (Carta[] fila : tableros.get(indice)) {
          for (Carta carta : fila) {
            vista.add(new JLabel(carta.obtenerNombre(), SwingConstants.CENTER));
          }
        }
        tarjeta.add(vista, BorderLayout.CENTER);
        this.contenedor.add(tarjeta);
      }
      this.revalidate();
      this.repaint();
      this.cantidadTableros = tableros.size();
    }

    String idLocal = modelo.obtenerJugadorLocal().obtenerNombre();
    boolean bloqueado = modelo.obtenerEstadoPartida() != juego.iniciarpartida.modelo.EstadoPartidaInicio.SELECCION
      || modelo.estaListo(idLocal);

    for (int indice = 0; indice < this.botones.size(); indice++) {
      JButton boton = this.botones.get(indice);
      String asignado = null;
      for (Jugador jugador : modelo.obtenerJugadores()) {
        if (modelo.obtenerTableroAsignado(jugador.obtenerNombre()) == indice) {
          asignado = jugador.obtenerNombre();
          break;
        }
      }
      boolean propio = idLocal.equals(asignado);
      boton.setEnabled(!bloqueado && (asignado == null || propio));
      boton.setText(propio ? "Tu tablero" : asignado == null
        ? "Elegir tablero " + (indice + 1)
        : "Tablero " + (indice + 1) + " - " + asignado);
      if (propio) {
        boton.setBackground(Color.GREEN);
      } else if (asignado != null) {
        boton.setBackground(Color.LIGHT_GRAY);
      } else {
        boton.setBackground(UIManager.getColor("Button.background"));
      }
    }
  }

  public void seleccionarTablero(int indiceTablero) {
    this.controlador.seleccionarTablero(indiceTablero);
  }
}

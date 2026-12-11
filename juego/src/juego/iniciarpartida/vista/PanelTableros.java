package juego.iniciarpartida.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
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
import juego.iniciarpartida.modelo.Carta;
import juego.iniciarpartida.modelo.IModeloInicio;
import juego.iniciarpartida.modelo.Jugador;

public class PanelTableros extends JPanel {

  private static final Color COLOR_TABLERO = new Color(0x1B5E20);
  private static final Color COLOR_BORDE_TABLERO = new Color(0x5D4037);
  private static final Color COLOR_CASILLA = new Color(0xFFF8E1);
  private static final Color COLOR_CASILLA_BORDE = new Color(0xA1887F);
  private static final Color COLOR_PROPIO = new Color(0xC8E6C9);
  private static final Color COLOR_OCUPADO = new Color(0xEEEEEE);

  private final ControladorInicio controlador;
  private final JPanel contenedor = new JPanel(new GridLayout(0, 2, 16, 16));
  private final List<JButton> botones = new ArrayList<>();
  private final List<JPanel> tarjetas = new ArrayList<>();

  private int cantidadTableros = -1;

  public PanelTableros(IModeloInicio modelo, ControladorInicio controlador) {
    this.controlador = controlador;
    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    contenedor.setOpaque(false);
    setOpaque(false);
    add(contenedor, BorderLayout.CENTER);
    this.actualizar(modelo);
  }

  public void actualizar(IModeloInicio modelo) {
    List<Carta[][]> tableros = modelo.obtenerTableros();
    if (tableros.size() != this.cantidadTableros) {
      this.contenedor.removeAll();
      this.botones.clear();
      this.tarjetas.clear();
      for (int indice = 0; indice < tableros.size(); indice++) {
        final int seleccionado = indice;
        Carta[][] tableroCartas = tableros.get(indice);
        int filas = tableroCartas.length;
        int columnas = tableroCartas[0].length;

        JPanel tarjeta = new JPanel(new BorderLayout(8, 8));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(0xBDBDBD), 1, true),
          BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        tarjeta.setBackground(Color.WHITE);

        JLabel titulo = new JLabel("Tablero " + (indice + 1), SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        tarjeta.add(titulo, BorderLayout.NORTH);

        JPanel tablero = new JPanel(new GridLayout(filas, columnas, 4, 4));
        tablero.setBackground(COLOR_TABLERO);
        tablero.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(COLOR_BORDE_TABLERO, 4, true),
          BorderFactory.createEmptyBorder(6, 6, 6, 6)));

        for (Carta[] fila : tableroCartas) {
          for (Carta carta : fila) {
            JLabel casilla = new JLabel("<html><center>" + carta.obtenerNombre() + "</center></html>", SwingConstants.CENTER);
            casilla.setOpaque(true);
            casilla.setBackground(COLOR_CASILLA);
            casilla.setForeground(Color.DARK_GRAY);
            casilla.setBorder(BorderFactory.createCompoundBorder(
              BorderFactory.createLineBorder(COLOR_CASILLA_BORDE, 1),
              BorderFactory.createEmptyBorder(4, 4, 4, 4)));
            casilla.setFont(casilla.getFont().deriveFont(Font.BOLD, 11f));
            casilla.setPreferredSize(new Dimension(95, 58));
            tablero.add(casilla);
          }
        }
        tarjeta.add(tablero, BorderLayout.CENTER);

        JButton elegir = new JButton("Elegir tablero " + (indice + 1));
        elegir.setFont(elegir.getFont().deriveFont(Font.BOLD, 12f));
        elegir.setFocusPainted(false);
        elegir.addActionListener(evento -> this.seleccionarTablero(seleccionado));
        tarjeta.add(elegir, BorderLayout.SOUTH);
        this.botones.add(elegir);
        this.tarjetas.add(tarjeta);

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
      JPanel tarjeta = this.tarjetas.get(indice);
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
        : "Ocupado por " + asignado);

      if (propio) {
        boton.setBackground(new Color(0x43A047));
        boton.setForeground(Color.WHITE);
        tarjeta.setBackground(COLOR_PROPIO);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(0x2E7D32), 2, true),
          BorderFactory.createEmptyBorder(9, 9, 9, 9)));
      } else if (asignado != null) {
        boton.setBackground(new Color(0xBDBDBD));
        boton.setForeground(Color.DARK_GRAY);
        tarjeta.setBackground(COLOR_OCUPADO);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(0xBDBDBD), 1, true),
          BorderFactory.createEmptyBorder(10, 10, 10, 10)));
      } else {
        boton.setBackground(UIManager.getColor("Button.background"));
        boton.setForeground(UIManager.getColor("Button.foreground"));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(0xBDBDBD), 1, true),
          BorderFactory.createEmptyBorder(10, 10, 10, 10)));
      }
    }
  }

  public void seleccionarTablero(int indiceTablero) {
    this.controlador.seleccionarTablero(indiceTablero);
  }
}

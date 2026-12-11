package juego.jugarloteria.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import juego.jugarloteria.controlador.ControladorJuego;
import juego.jugarloteria.modelo.Carta;
import juego.jugarloteria.modelo.Jugador;

public class PanelJugador extends JPanel {

  private static final int FILAS_TABLERO = 4;
  private static final int COLUMNAS_TABLERO = 4;
  private static final Color COLOR_TABLERO = new Color(0x1B5E20);
  private static final Color COLOR_BORDE_TABLERO = new Color(0x5D4037);
  private static final Color COLOR_CASILLA = new Color(0xFFF8E1);
  private static final Color COLOR_CASILLA_BORDE = new Color(0xA1887F);
  private static final Color COLOR_MARCADA = new Color(0xA5D6A7);
  private static final Color COLOR_GRITADA = new Color(0xFFE082);

  private final Jugador jugador;
  private final ControladorJuego controlador;
  private final JButton[][] botones = new JButton[FILAS_TABLERO][COLUMNAS_TABLERO];

  public PanelJugador(Jugador jugador, ControladorJuego controlador, boolean editable) {
    this.jugador = jugador;
    this.controlador = controlador;

    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(new Color(0xBDBDBD), 1, true),
      BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    setBackground(Color.WHITE);

    JLabel titulo = new JLabel(jugador.obtenerNombre(), SwingConstants.CENTER);
    titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
    add(titulo, BorderLayout.NORTH);

    JPanel tablero = new JPanel(new GridLayout(FILAS_TABLERO, COLUMNAS_TABLERO, 4, 4));
    tablero.setBackground(COLOR_TABLERO);
    tablero.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(COLOR_BORDE_TABLERO, 4, true),
      BorderFactory.createEmptyBorder(6, 6, 6, 6)));
    for (int f = 0; f < FILAS_TABLERO; f++) {
      final int fila = f;
      for (int c = 0; c < COLUMNAS_TABLERO; c++) {
        final int columna = c;
        JButton casilla = new JButton("<html><center>" + jugador.obtenerCarta(fila, columna).obtenerNombre() + "</center></html>");
        casilla.setEnabled(editable);
        casilla.setOpaque(true);
        casilla.setFocusPainted(false);
        casilla.setBackground(COLOR_CASILLA);
        casilla.setForeground(Color.DARK_GRAY);
        casilla.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(COLOR_CASILLA_BORDE, 1),
          BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        casilla.setFont(casilla.getFont().deriveFont(Font.BOLD, 11f));
        casilla.setPreferredSize(new Dimension(95, 58));
        casilla.addActionListener(evento -> seleccionarCasilla(fila, columna));
        tablero.add(casilla);
        this.botones[fila][columna] = casilla;
      }
    }
    add(tablero, BorderLayout.CENTER);
  }

  public void seleccionarCasilla(int fila, int columna) {
    this.controlador.seleccionarCasilla(this.jugador, fila, columna);
  }

  public void actualizar(Carta cartaGritada) {
    for (int f = 0; f < FILAS_TABLERO; f++) {
      for (int c = 0; c < COLUMNAS_TABLERO; c++) {
        Color fondo = COLOR_CASILLA;
        if (jugador.obtenerMarcada(f, c)) {
          fondo = COLOR_MARCADA;
        } else if (jugador.obtenerCarta(f, c).esMisma(cartaGritada)) {
          fondo = COLOR_GRITADA;
        }
        JButton boton = this.botones[f][c];
        boton.setBackground(fondo);
        boton.setForeground(Color.DARK_GRAY);
        boton.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(jugador.obtenerMarcada(f, c) ? new Color(0x2E7D32) : COLOR_CASILLA_BORDE, jugador.obtenerMarcada(f, c) ? 2 : 1),
          BorderFactory.createEmptyBorder(4, 4, 4, 4)));
      }
    }
  }
}

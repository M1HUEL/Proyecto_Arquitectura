package juego.modelo;

import java.util.ArrayList;
import java.util.List;

public class Jugador {

  private final String nombre;
  private int puntaje;
  private final String imagen;
  private final Carta[][] cartas;
  private boolean[][] marcadas;
  private final List<Patron> patrones = new ArrayList<>();

  public Jugador(String nombre, int puntaje, String imagen, Carta[][] cartas) {
    this.nombre = nombre;
    this.puntaje = puntaje;
    this.imagen = imagen;
    this.cartas = cartas;
    this.marcadas = new boolean[cartas.length][cartas[0].length];
  }

  public void establecerPuntaje(int puntos) {
    this.puntaje = Math.max(puntos, 0);
  }

  public String obtenerNombre() {
    return this.nombre;
  }

  public int obtenerPuntaje() {
    return this.puntaje;
  }

  public String obtenerImagen() {
    return this.imagen;
  }

  public Carta obtenerCarta(int fila, int columna) {
    return cartas[fila][columna];
  }

  public boolean obtenerMarcada(int fila, int columna) {
    return marcadas[fila][columna];
  }

  public void seleccionarCasilla(int fila, int columna) {
    marcadas[fila][columna] = !marcadas[fila][columna];
  }

  public Carta[][] obtenerCartas() {
    return cartas;
  }

  public boolean[][] obtenerMarcadas() {
    return marcadas;
  }

  public List<Patron> obtenerPatrones() {
    return this.patrones;
  }

  public void agregarPatron(Patron patron) {
    this.patrones.add(patron);
  }
}

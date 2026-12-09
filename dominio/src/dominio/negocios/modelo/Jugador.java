package dominio.negocios.modelo;

import java.util.ArrayList;
import java.util.List;

public class Jugador {

  private final String id;
  private final String nombre;
  private Tablero tablero;
  private final List<Patron> patrones = new ArrayList<>();
  private int puntos;

  public Jugador(String id, String nombre, Tablero tablero) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    if (tablero == null) {
      throw new IllegalArgumentException("El tablero del jugador no puede ser nulo");
    }
    this.id = id;
    this.nombre = nombre == null ? id : nombre;
    this.tablero = tablero;
  }

  public String obtenerId() {
    return this.id;
  }

  public String obtenerNombre() {
    return this.nombre;
  }

  public Tablero obtenerTablero() {
    return this.tablero;
  }

  public void establecerTablero(Tablero tablero) {
    if (tablero == null) {
      throw new IllegalArgumentException("El tablero del jugador no puede ser nulo");
    }
    this.tablero = tablero;
  }

  public boolean marcarCasilla(int fila, int columna) {
    return this.tablero.marcarCasilla(fila, columna);
  }

  public boolean cumplePatron(Patron patron) {
    return this.tablero.cumplePatron(patron);
  }

  public boolean agregarPatron(Patron patron) {
    if (patron == null || this.patrones.contains(patron)) {
      return false;
    }
    this.patrones.add(patron);
    return true;
  }

  public List<Patron> obtenerPatrones() {
    return List.copyOf(this.patrones);
  }

  public boolean tienePatron(Patron patron) {
    return this.patrones.contains(patron);
  }

  public boolean tienePatrones() {
    return !this.patrones.isEmpty();
  }

  public void sumarPuntos(int puntos) {
    this.puntos += puntos;
  }

  public int obtenerPuntos() {
    return this.puntos;
  }
}

package juego.iniciarpartida.modelo;

public class Jugador {

  private final String nombre;
  private EstadoJugadorInicio estado;
  private int tablero;

  public Jugador(String nombre) {
    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException("El nombre del jugador no puede estar vacío");
    }
    this.nombre = nombre;
    this.estado = EstadoJugadorInicio.ELIGIENDO;
    this.tablero = -1;
  }

  public String obtenerNombre() {
    return this.nombre;
  }

  public EstadoJugadorInicio obtenerEstado() {
    return this.estado;
  }

  public void establecerEstado(EstadoJugadorInicio estado) {
    this.estado = estado == null ? EstadoJugadorInicio.ELIGIENDO : estado;
  }

  public int obtenerTablero() {
    return this.tablero;
  }

  public void establecerTablero(int tablero) {
    this.tablero = tablero;
  }
}

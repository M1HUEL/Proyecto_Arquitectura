package dominio.negocios.modelo;

public final class Casilla {

  private final int fila;
  private final int columna;
  private final Carta carta;
  private boolean marcada;

  public Casilla(int fila, int columna, Carta carta) {
    if (fila < 0 || columna < 0) {
      throw new IllegalArgumentException("La fila y la columna no pueden ser negativas");
    }
    if (carta == null) {
      throw new IllegalArgumentException("La casilla necesita una carta");
    }
    this.fila = fila;
    this.columna = columna;
    this.carta = carta;
  }

  public int obtenerFila() {
    return this.fila;
  }

  public int obtenerColumna() {
    return this.columna;
  }

  public Carta obtenerCarta() {
    return this.carta;
  }

  public boolean estaMarcada() {
    return this.marcada;
  }

  public boolean marcarCasilla() {
    if (this.marcada) {
      return false;
    }
    this.marcada = true;
    return true;
  }
}

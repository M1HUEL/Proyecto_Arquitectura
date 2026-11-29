package dominio.negocios.modelo;

import java.util.ArrayList;
import java.util.List;

public class Tablero {

  private final Casilla[][] casillas;

  public Tablero(Carta[][] cartas) {
    if (cartas == null || cartas.length == 0 || cartas[0].length == 0) {
      throw new IllegalArgumentException("El tablero no puede estar vacío");
    }
    int columnas = cartas[0].length;
    for (Carta[] fila : cartas) {
      if (fila == null || fila.length != columnas) {
        throw new IllegalArgumentException("Todas las filas deben tener la misma cantidad de cartas");
      }
    }
    this.casillas = new Casilla[cartas.length][columnas];
    for (int fila = 0; fila < cartas.length; fila++) {
      for (int columna = 0; columna < columnas; columna++) {
        this.casillas[fila][columna] = new Casilla(fila, columna, cartas[fila][columna]);
      }
    }
  }

  public Patron obtenerPatron(String nombre) {
    if (nombre == null) {
      return null;
    }
    String buscado = nombre.trim();
    for (Patron patron : Patron.values()) {
      if (patron.obtenerNombre().equalsIgnoreCase(buscado)) {
        return patron;
      }
    }
    return null;
  }

  public int obtenerFilas() {
    return this.casillas.length;
  }

  public int obtenerColumnas() {
    return this.casillas[0].length;
  }

  public boolean marcarCasilla(int fila, int columna) {
    if (!estaDentro(fila, columna)) {
      return false;
    }
    return this.casillas[fila][columna].marcarCasilla();
  }

  public boolean cumplePatron(Patron patron) {
    if (patron == null) {
      return false;
    }
    boolean[][] marcadas = obtenerMarcadas();
    int filas = marcadas.length;
    int columnas = marcadas[0].length;
    return switch (patron) {
      case CHORRO ->
        validarAlgunaFilaCompleta(marcadas, columnas) || validarAlgunaColumnaCompleta(marcadas, filas, columnas);
      case CRUZ ->
        validarAlgunaFilaCompleta(marcadas, columnas) && validarAlgunaColumnaCompleta(marcadas, filas, columnas);
      case DIAGONAL ->
        validarDiagonalesCompletas(marcadas, filas, columnas);
      case ESQUINAS ->
        validarEsquinas(marcadas, filas, columnas);
      case CARTA_LLENA ->
        validarCartaLlena(marcadas);
    };
  }

  public List<Casilla> obtenerCasillas() {
    List<Casilla> lista = new ArrayList<>();
    for (Casilla[] fila : this.casillas) {
      for (Casilla casilla : fila) {
        lista.add(casilla);
      }
    }
    return List.copyOf(lista);
  }

  public Carta obtenerCarta(int fila, int columna) {
    if (!estaDentro(fila, columna)) {
      return null;
    }
    return this.casillas[fila][columna].obtenerCarta();
  }

  public Carta[][] obtenerCartas() {
    Carta[][] copia = new Carta[obtenerFilas()][];
    for (int fila = 0; fila < obtenerFilas(); fila++) {
      copia[fila] = new Carta[obtenerColumnas()];
      for (int columna = 0; columna < obtenerColumnas(); columna++) {
        copia[fila][columna] = this.casillas[fila][columna].obtenerCarta();
      }
    }
    return copia;
  }

  public boolean[][] obtenerMarcadas() {
    boolean[][] copia = new boolean[obtenerFilas()][obtenerColumnas()];
    for (int fila = 0; fila < obtenerFilas(); fila++) {
      for (int columna = 0; columna < obtenerColumnas(); columna++) {
        copia[fila][columna] = this.casillas[fila][columna].estaMarcada();
      }
    }
    return copia;
  }

  private boolean validarAlgunaFilaCompleta(boolean[][] marcadas, int columnas) {
    for (int fila = 0; fila < marcadas.length; fila++) {
      if (validarFilaCompleta(marcadas, fila, columnas)) {
        return true;
      }
    }
    return false;
  }

  private boolean validarAlgunaColumnaCompleta(boolean[][] marcadas, int filas, int columnas) {
    for (int columna = 0; columna < columnas; columna++) {
      if (validarColumnaCompleta(marcadas, columna, filas)) {
        return true;
      }
    }
    return false;
  }

  private boolean validarFilaCompleta(boolean[][] marcadas, int fila, int columnas) {
    for (int columna = 0; columna < columnas; columna++) {
      if (!marcadas[fila][columna]) {
        return false;
      }
    }
    return true;
  }

  private boolean validarColumnaCompleta(boolean[][] marcadas, int columna, int filas) {
    for (int fila = 0; fila < filas; fila++) {
      if (!marcadas[fila][columna]) {
        return false;
      }
    }
    return true;
  }

  private boolean validarDiagonalesCompletas(boolean[][] marcadas, int filas, int columnas) {
    boolean principal = filas == columnas;
    boolean secundaria = filas == columnas;
    for (int i = 0; i < Math.min(filas, columnas); i++) {
      principal &= marcadas[i][i];
      secundaria &= marcadas[i][columnas - 1 - i];
    }
    return principal || secundaria;
  }

  private boolean validarEsquinas(boolean[][] marcadas, int filas, int columnas) {
    return filas >= 2 && columnas >= 2
      && marcadas[0][0]
      && marcadas[0][columnas - 1]
      && marcadas[filas - 1][0]
      && marcadas[filas - 1][columnas - 1];
  }

  private boolean validarCartaLlena(boolean[][] marcadas) {
    for (boolean[] fila : marcadas) {
      for (boolean marcada : fila) {
        if (!marcada) {
          return false;
        }
      }
    }
    return true;
  }

  private boolean estaDentro(int fila, int columna) {
    return fila >= 0 && fila < obtenerFilas() && columna >= 0 && columna < obtenerColumnas();
  }
}

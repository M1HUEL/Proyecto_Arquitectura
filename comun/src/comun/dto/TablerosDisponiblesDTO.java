package comun.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public record TablerosDisponiblesDTO(
  List<List<CartaDTO>> tableros,
  List<JugadorDTO> jugadores,
  int filas,
  int columnas) implements Serializable {

  private static final long serialVersionUID = 1L;

  public TablerosDisponiblesDTO {
    if (tableros == null || tableros.isEmpty()) {
      throw new IllegalArgumentException("Deben haber tableros disponibles");
    }
    if (jugadores == null || jugadores.isEmpty()) {
      throw new IllegalArgumentException("Deben haber jugadores");
    }
    if (filas <= 0 || columnas <= 0) {
      throw new IllegalArgumentException("El tablero debe tener filas y columnas");
    }
    List<List<CartaDTO>> copias = new ArrayList<>();
    for (List<CartaDTO> tablero : tableros) {
      if (tablero == null || tablero.size() != filas * columnas) {
        throw new IllegalArgumentException("Cada tablero debe tener filas * columnas cartas");
      }
      copias.add(List.copyOf(tablero));
    }
    tableros = List.copyOf(copias);
    jugadores = List.copyOf(jugadores);
  }
}

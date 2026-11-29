package comun.dto;

import java.io.Serializable;
import java.util.List;

public record PartidaDTO(
  List<CartaDTO> cartas,
  List<JugadorDTO> jugadores,
  int filas,
  int columnas) implements Serializable {

  private static final long serialVersionUID = 1L;

  public PartidaDTO {
    if (cartas == null || cartas.isEmpty()) {
      throw new IllegalArgumentException("La partida necesita cartas");
    }
    if (jugadores == null || jugadores.isEmpty()) {
      throw new IllegalArgumentException("La partida necesita jugadores");
    }
    if (filas <= 0 || columnas <= 0) {
      throw new IllegalArgumentException("El tablero debe tener filas y columnas");
    }
    if (cartas.size() < filas * columnas) {
      throw new IllegalArgumentException("No hay cartas suficientes para el tablero");
    }
    cartas = List.copyOf(cartas);
    jugadores = List.copyOf(jugadores);
  }
}

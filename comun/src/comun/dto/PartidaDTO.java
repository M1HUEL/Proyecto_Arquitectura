package comun.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public record PartidaDTO(
  List<CartaDTO> cartas,
  List<JugadorDTO> jugadores,
  int filas,
  int columnas,
  List<List<CartaDTO>> tableros) implements Serializable {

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
    if (tableros == null || tableros.size() != jugadores.size()) {
      throw new IllegalArgumentException("Debe haber un tablero por jugador");
    }
    List<List<CartaDTO>> copias = new ArrayList<>();
    for (List<CartaDTO> tablero : tableros) {
      if (tablero == null || tablero.size() != filas * columnas) {
        throw new IllegalArgumentException("Cada tablero debe tener filas * columnas cartas");
      }
      copias.add(List.copyOf(tablero));
    }
    cartas = List.copyOf(cartas);
    jugadores = List.copyOf(jugadores);
    tableros = List.copyOf(copias);
  }

  public PartidaDTO(List<CartaDTO> cartas, List<JugadorDTO> jugadores, int filas, int columnas) {
    this(cartas, jugadores, filas, columnas, tablerosPorDefecto(cartas, jugadores, filas, columnas));
  }

  private static List<List<CartaDTO>> tablerosPorDefecto(
    List<CartaDTO> cartas, List<JugadorDTO> jugadores, int filas, int columnas) {
    List<CartaDTO> primeras = new ArrayList<>(cartas.subList(0, filas * columnas));
    List<List<CartaDTO>> tableros = new ArrayList<>();
    for (int jugador = 0; jugador < jugadores.size(); jugador++) {
      tableros.add(new ArrayList<>(primeras));
    }
    return tableros;
  }
}

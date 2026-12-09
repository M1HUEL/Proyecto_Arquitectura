package comun.dto;

import java.io.Serializable;

public record SeleccionTableroDTO(String idJugador, int indiceTablero) implements Serializable {

  private static final long serialVersionUID = 1L;

  public SeleccionTableroDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    if (indiceTablero < 0) {
      throw new IllegalArgumentException("El índice del tablero no puede ser negativo");
    }
  }
}

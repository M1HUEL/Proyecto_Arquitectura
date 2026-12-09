package comun.dto;

import java.io.Serializable;

public record SalirPartidaDTO(String idJugador) implements Serializable {

  private static final long serialVersionUID = 1L;

  public SalirPartidaDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
  }
}

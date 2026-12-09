package comun.dto;

import java.io.Serializable;

public record EstadoJugadorDTO(String idJugador, boolean listo) implements Serializable {

  private static final long serialVersionUID = 1L;

  public EstadoJugadorDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
  }
}

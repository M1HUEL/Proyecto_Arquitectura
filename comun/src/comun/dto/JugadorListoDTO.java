package comun.dto;

import java.io.Serializable;

public record JugadorListoDTO(String idJugador) implements Serializable {

  private static final long serialVersionUID = 1L;

  public JugadorListoDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
  }
}

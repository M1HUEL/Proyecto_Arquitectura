package comun.dto;

import java.io.Serializable;

public record PartidaCanceladaDTO(String idJugador, String motivo) implements Serializable {

  private static final long serialVersionUID = 1L;

  public PartidaCanceladaDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    motivo = motivo == null ? "" : motivo;
  }
}

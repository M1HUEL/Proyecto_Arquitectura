package comun.dto;

import java.io.Serializable;

public record PartidaTerminadaDTO(
  boolean termino, String idJugadorGanador, String motivo) implements Serializable {

  private static final long serialVersionUID = 1L;

  public PartidaTerminadaDTO {
    idJugadorGanador = idJugadorGanador == null ? "" : idJugadorGanador;
    motivo = motivo == null ? "" : motivo;
  }
}

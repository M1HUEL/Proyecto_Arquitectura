package comun.dto;

import java.io.Serializable;

public record VictoriaValidadaDTO(String idJugador, boolean valido, String motivo) implements Serializable {

  private static final long serialVersionUID = 1L;

  public VictoriaValidadaDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    motivo = motivo == null ? "" : motivo;
  }

  public VictoriaValidadaDTO(ValidarVictoriaDTO solicitud, boolean valido, String motivo) {
    this(solicitud.idJugador(), valido, motivo);
  }
}

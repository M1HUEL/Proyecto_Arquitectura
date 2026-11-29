package comun.dto;

import java.io.Serializable;

public record PatronValidadoDTO(
  String idJugador, String nombrePatron, boolean valido, int puntos) implements Serializable {

  private static final long serialVersionUID = 1L;

  public PatronValidadoDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    nombrePatron = nombrePatron == null ? "" : nombrePatron;
    puntos = Math.max(puntos, 0);
  }

  public PatronValidadoDTO(ValidarPatronDTO solicitud, boolean valido, int puntos) {
    this(solicitud.idJugador(), solicitud.nombrePatron(), valido, puntos);
  }
}

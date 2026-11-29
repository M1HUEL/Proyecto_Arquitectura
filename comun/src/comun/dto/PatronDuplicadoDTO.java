package comun.dto;

import java.io.Serializable;

public record PatronDuplicadoDTO(
  String idJugador, String nombrePatron) implements Serializable {

  private static final long serialVersionUID = 1L;

  public PatronDuplicadoDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    nombrePatron = nombrePatron == null ? "" : nombrePatron;
  }

  public PatronDuplicadoDTO(ValidarPatronDTO solicitud) {
    this(solicitud.idJugador(), solicitud.nombrePatron());
  }
}

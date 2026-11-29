package comun.dto;

import java.io.Serializable;

public record ValidarPatronDTO(String idJugador, String nombrePatron) implements Serializable {

  private static final long serialVersionUID = 1L;

  public ValidarPatronDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    if (nombrePatron == null || nombrePatron.isBlank()) {
      throw new IllegalArgumentException("El nombre del patrón no puede estar vacío");
    }
  }
}

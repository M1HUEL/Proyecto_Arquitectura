package comun.dto;

import java.io.Serializable;

public record DesuscripcionDTO(String idSuscriptor) implements Serializable {

  private static final long serialVersionUID = 1L;

  public DesuscripcionDTO {
    if (idSuscriptor == null || idSuscriptor.isBlank()) {
      throw new IllegalArgumentException("El id del suscriptor no puede estar vacío");
    }
  }
}

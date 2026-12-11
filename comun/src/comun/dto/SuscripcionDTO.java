package comun.dto;

import comun.tema.Tema;
import java.io.Serializable;

public record SuscripcionDTO(String idSuscriptor, Tema tema, String host, int puerto) implements Serializable {

  private static final long serialVersionUID = 1L;

  public SuscripcionDTO {
    if (idSuscriptor == null || idSuscriptor.isBlank()) {
      throw new IllegalArgumentException("El id del suscriptor no puede estar vacío");
    }
    if (tema == null) {
      throw new IllegalArgumentException("El tema no puede ser nulo");
    }
    if (host == null || host.isBlank()) {
      throw new IllegalArgumentException("El host no puede estar vacío");
    }
    if (puerto <= 0 || puerto > 65535) {
      throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535");
    }
  }
}

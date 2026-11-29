package comun.dto;

import java.io.Serializable;

public record CartaDTO(String nombre, String imagen, int cartasRestantes) implements Serializable {

  private static final long serialVersionUID = 1L;

  public CartaDTO {
    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException("El nombre de la carta no puede estar vacío");
    }
    imagen = imagen == null ? "" : imagen;
    if (cartasRestantes < 0) {
      throw new IllegalArgumentException("Las cartas restantes no pueden ser negativas");
    }
  }

  public CartaDTO(String nombre, String imagen) {
    this(nombre, imagen, 0);
  }
}

package dominio.negocios.modelo;

import java.util.Objects;

public final class Carta {

  private final String nombre;
  private final String imagen;

  public Carta(String nombre, String imagen) {
    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException("El nombre de la carta no puede estar vacío");
    }
    this.nombre = nombre;
    this.imagen = imagen == null ? "" : imagen;
  }

  public String obtenerNombre() {
    return this.nombre;
  }

  public String obtenerImagen() {
    return this.imagen;
  }

  @Override
  public boolean equals(Object otro) {
    if (this == otro) {
      return true;
    }
    if (!(otro instanceof Carta carta)) {
      return false;
    }
    return this.nombre.equals(carta.nombre) && this.imagen.equals(carta.imagen);
  }

  @Override
  public int hashCode() {
    return Objects.hash(this.nombre, this.imagen);
  }

  @Override
  public String toString() {
    return this.nombre;
  }
}

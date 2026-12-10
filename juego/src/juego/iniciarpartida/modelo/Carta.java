package juego.iniciarpartida.modelo;

public class Carta {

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
}

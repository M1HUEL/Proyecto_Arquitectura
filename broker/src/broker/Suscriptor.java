package broker;

import comun.tema.Tema;

public class Suscriptor {

  private final String id;
  private final Tema tema;
  private final String host;
  private final int puerto;

  public Suscriptor(String id, Tema tema, String host, int puerto) {
    if (id == null || id.isBlank()) {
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
    this.id = id;
    this.tema = tema;
    this.host = host;
    this.puerto = puerto;
  }

  public String obtenerId() {
    return this.id;
  }

  public Tema obtenerTema() {
    return this.tema;
  }

  public String obtenerHost() {
    return this.host;
  }

  public int obtenerPuerto() {
    return this.puerto;
  }
}

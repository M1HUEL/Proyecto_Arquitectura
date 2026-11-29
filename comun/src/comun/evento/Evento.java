package comun.evento;

import comun.tema.Tema;
import java.io.Serializable;

public record Evento(Tema tema, Serializable contenido, String idSolicitud) implements Serializable {

  private static final long serialVersionUID = 1L;

  public Evento {
    if (tema == null) {
      throw new IllegalArgumentException("El tema no puede ser nulo");
    }
    contenido = contenido == null ? "" : contenido;
    idSolicitud = idSolicitud == null ? "" : idSolicitud;
  }

  public Evento(Tema tema, Serializable contenido) {
    this(tema, contenido, "");
  }

  public Evento(Tema tema, String contenido, String idSolicitud) {
    this(tema, (Serializable) contenido, idSolicitud);
  }

  public Evento(Tema tema, String contenido) {
    this(tema, contenido, "");
  }

  public <T> T contenido(Class<T> tipo) {
    if (tipo == null) {
      throw new IllegalArgumentException("El tipo no puede ser nulo");
    }
    return tipo.cast(this.contenido);
  }
}

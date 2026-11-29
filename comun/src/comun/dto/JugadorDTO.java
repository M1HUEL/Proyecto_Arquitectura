package comun.dto;

import java.io.Serializable;

public record JugadorDTO(String idJugador, String nombre) implements Serializable {

  private static final long serialVersionUID = 1L;

  public JugadorDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    nombre = nombre == null ? "" : nombre;
  }
}

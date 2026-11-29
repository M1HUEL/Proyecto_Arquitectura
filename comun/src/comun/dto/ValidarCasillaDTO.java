package comun.dto;

import java.io.Serializable;

public record ValidarCasillaDTO(String idJugador, int fila, int columna) implements Serializable {

  private static final long serialVersionUID = 1L;

  public ValidarCasillaDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    if (fila < 0 || columna < 0) {
      throw new IllegalArgumentException("La fila y la columna no pueden ser negativas");
    }
  }
}

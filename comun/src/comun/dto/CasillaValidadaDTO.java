package comun.dto;

import java.io.Serializable;

public record CasillaValidadaDTO(
  String idJugador, int fila, int columna, boolean valido, int puntos) implements Serializable {

  private static final long serialVersionUID = 1L;

  public CasillaValidadaDTO {
    if (idJugador == null || idJugador.isBlank()) {
      throw new IllegalArgumentException("El id del jugador no puede estar vacío");
    }
    puntos = Math.max(puntos, 0);
  }

  public CasillaValidadaDTO(ValidarCasillaDTO solicitud, boolean valido, int puntos) {
    this(solicitud.idJugador(), solicitud.fila(), solicitud.columna(), valido, puntos);
  }
}

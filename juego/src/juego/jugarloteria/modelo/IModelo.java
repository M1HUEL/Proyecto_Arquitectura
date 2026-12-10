package juego.jugarloteria.modelo;

import java.util.List;

public interface IModelo {

  List<Jugador> obtenerJugadores();

  Carta obtenerCartaActual();

  int obtenerCartasRestantes();

  Jugador obtenerGanador();

  TipoMensaje obtenerTipoMensaje();

  Jugador obtenerJugadorMensaje();

  Patron obtenerPatronSeleccionado();
}

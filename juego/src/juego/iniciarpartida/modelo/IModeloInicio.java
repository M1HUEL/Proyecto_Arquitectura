package juego.iniciarpartida.modelo;

import java.util.List;

public interface IModeloInicio {

  List<Carta[][]> obtenerTableros();

  List<Jugador> obtenerJugadores();

  Jugador obtenerJugadorLocal();

  EstadoJugadorInicio obtenerEstado(String idJugador);

  int obtenerTableroAsignado(String idJugador);

  boolean estaListo(String idJugador);

  TipoMensajeInicio obtenerTipoMensaje();

  Jugador obtenerJugadorMensaje();

  EstadoPartidaInicio obtenerEstadoPartida();
}

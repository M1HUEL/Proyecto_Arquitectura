package juego.iniciarpartida.fachada;

import juego.iniciarpartida.modelo.Jugador;

public interface IFachadaInicio {

  void validarTablero(Jugador jugador, int indiceTablero);

  void confirmarListo(Jugador jugador);

  void salir(Jugador jugador);
}

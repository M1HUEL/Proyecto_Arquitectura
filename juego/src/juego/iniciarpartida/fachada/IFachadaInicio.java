package juego.iniciarpartida.fachada;

import juego.iniciarpartida.modelo.Jugador;

public interface IFachadaInicio {

  void suscribir(String idSuscriptor, String host, int puerto);

  void desuscribir(String idSuscriptor);

  void validarTablero(Jugador jugador, int indiceTablero);

  void confirmarListo(Jugador jugador);

  void salir(Jugador jugador);
}

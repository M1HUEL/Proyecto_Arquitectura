package juego.partida.fachada;

import juego.partida.modelo.Jugador;
import juego.partida.modelo.Patron;

public interface IFachada {

  void validarCasilla(Jugador jugador, int fila, int columna);

  void validarPatron(Jugador jugador, Patron patron);

  void validarVictoria(Jugador jugador);
}

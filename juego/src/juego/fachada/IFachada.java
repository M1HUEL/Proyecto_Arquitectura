package juego.fachada;

import juego.modelo.Jugador;
import juego.modelo.Patron;

public interface IFachada {

  void validarCasilla(Jugador jugador, int fila, int columna);

  void validarPatron(Jugador jugador, Patron patron);

  void validarVictoria(Jugador jugador);
}

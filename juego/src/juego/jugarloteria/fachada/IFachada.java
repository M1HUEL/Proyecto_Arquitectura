package juego.jugarloteria.fachada;

import juego.jugarloteria.modelo.Jugador;
import juego.jugarloteria.modelo.Patron;

public interface IFachada {

  void validarCasilla(Jugador jugador, int fila, int columna);

  void validarPatron(Jugador jugador, Patron patron);

  void validarVictoria(Jugador jugador);
}

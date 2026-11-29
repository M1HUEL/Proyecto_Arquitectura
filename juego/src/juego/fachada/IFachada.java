package juego.fachada;

import java.util.List;
import juego.modelo.Carta;
import juego.modelo.Jugador;
import juego.modelo.Patron;

public interface IFachada {

  boolean validarCasilla(Jugador jugador, Carta cartaGritada, int fila, int columna);

  boolean validarPatron(List<Jugador> jugadores, Jugador jugador, Patron patron);

  boolean validarVictoria(Jugador jugador, Jugador ganador);
}

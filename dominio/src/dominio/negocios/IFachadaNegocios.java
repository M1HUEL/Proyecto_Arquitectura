package dominio.negocios;

import dominio.negocios.modelo.Carta;
import dominio.negocios.modelo.Jugador;
import java.util.List;

public interface IFachadaNegocios {

  List<Carta> obtenerCartas();

  List<Jugador> obtenerJugadores();

  boolean validarCasilla(String idJugador, int fila, int columna);

  boolean validarPatron(String idJugador, String nombrePatron);

  boolean validarPatronDuplicado(String idJugador, String nombrePatron);

  boolean validarVictoria(String idJugador);

  Carta cantarSiguienteCarta();

  boolean quedanCartas();

  int obtenerCartasRestantes();

  Jugador obtenerGanador();
}

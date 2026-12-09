package dominio.negocios;

import dominio.negocios.modelo.Carta;
import dominio.negocios.modelo.Jugador;
import dominio.negocios.modelo.Tablero;
import java.util.List;

public interface IFachadaNegocios {

  List<Carta> obtenerCartas();

  List<Jugador> obtenerJugadores();

  List<Tablero> obtenerTableros();

  boolean seleccionarTablero(String idJugador, int indiceTablero);

  boolean confirmarListo(String idJugador);

  boolean salir(String idJugador);

  boolean todosListos();

  void marcarIniciada();

  int obtenerTableroAsignado(String idJugador);

  boolean estaListo(String idJugador);

  boolean estaCancelada();

  boolean estaIniciada();

  boolean validarCasilla(String idJugador, int fila, int columna);

  boolean validarPatron(String idJugador, String nombrePatron);

  boolean validarPatronDuplicado(String idJugador, String nombrePatron);

  boolean validarVictoria(String idJugador);

  Carta cantarSiguienteCarta();

  boolean quedanCartas();

  int obtenerCartasRestantes();

  Jugador obtenerGanador();
}

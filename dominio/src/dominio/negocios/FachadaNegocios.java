package dominio.negocios;

import dominio.negocios.modelo.Baraja;
import dominio.negocios.modelo.Carta;
import dominio.negocios.modelo.Jugador;
import dominio.negocios.modelo.Mazo;
import dominio.negocios.modelo.Partida;
import java.util.ArrayList;
import java.util.List;

public class FachadaNegocios implements IFachadaNegocios {

  private final Partida partida;

  public FachadaNegocios(List<String> nombresJugadores) {
    Baraja baraja = new Baraja();

    List<Jugador> jugadores = new ArrayList<>();
    if (nombresJugadores != null) {
      for (String nombre : nombresJugadores) {
        jugadores.add(new Jugador(nombre, nombre, baraja.crearTablero()));
      }
    }
    this.partida = new Partida(baraja.crearMazo(), jugadores);
  }

  public FachadaNegocios(Mazo mazo, List<Jugador> jugadores) {
    this.partida = new Partida(mazo, jugadores);
  }

  @Override
  public List<Carta> obtenerCartas() {
    return this.partida.obtenerCartas();
  }

  @Override
  public List<Jugador> obtenerJugadores() {
    return this.partida.obtenerJugadores();
  }

  @Override
  public boolean validarCasilla(String idJugador, int fila, int columna) {
    return this.partida.validarCasilla(idJugador, fila, columna);
  }

  @Override
  public boolean validarPatron(String idJugador, String nombrePatron) {
    return this.partida.validarPatron(idJugador, nombrePatron);
  }

  @Override
  public boolean validarPatronDuplicado(String idJugador, String nombrePatron) {
    return this.partida.validarPatronDuplicado(idJugador, nombrePatron);
  }

  @Override
  public boolean validarVictoria(String idJugador) {
    return this.partida.validarVictoria(idJugador);
  }

  @Override
  public Carta cantarSiguienteCarta() {
    return this.partida.cantarSiguienteCarta();
  }

  @Override
  public boolean quedanCartas() {
    return this.partida.quedanCartas();
  }

  @Override
  public int obtenerCartasRestantes() {
    return this.partida.obtenerCartasRestantes();
  }

  @Override
  public Jugador obtenerGanador() {
    return this.partida.obtenerGanador();
  }
}

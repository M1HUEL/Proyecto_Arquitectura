package dominio.negocios.modelo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Partida {

  private final Mazo mazo;
  private final Map<String, Jugador> jugadores = new LinkedHashMap<>();
  private Carta cartaActual;
  private Jugador ganador;

  public Partida(Mazo mazo, List<Jugador> jugadores) {
    this.mazo = mazo == null ? new Mazo(List.of()) : mazo;
    if (jugadores != null) {
      for (Jugador jugador : jugadores) {
        this.jugadores.put(jugador.obtenerId(), jugador);
      }
    }
  }

  public List<Carta> obtenerCartas() {
    return this.mazo.obtenerCartas();
  }

  public List<Jugador> obtenerJugadores() {
    return List.copyOf(this.jugadores.values());
  }

  public Jugador obtenerJugador(String idJugador) {
    return this.jugadores.get(idJugador);
  }

  public boolean validarCasilla(String idJugador, int fila, int columna) {
    Jugador jugador = this.obtenerJugador(idJugador);
    if (jugador == null) {
      return false;
    }
    Carta cartaCasilla = jugador.obtenerTablero().obtenerCarta(fila, columna);
    if (cartaCasilla == null || this.cartaActual == null
      || !cartaCasilla.obtenerNombre().equals(this.cartaActual.obtenerNombre())) {
      return false;
    }
    if (!jugador.marcarCasilla(fila, columna)) {
      return false;
    }
    jugador.sumarPuntos(1);
    return true;
  }

  public boolean validarPatron(String idJugador, String nombrePatron) {
    Jugador jugador = this.obtenerJugador(idJugador);
    if (jugador == null) {
      return false;
    }
    Patron patron = jugador.obtenerTablero().obtenerPatron(nombrePatron);
    if (patron == null || !jugador.cumplePatron(patron)) {
      return false;
    }
    if (!jugador.agregarPatron(patron)) {
      return false;
    }
    jugador.sumarPuntos(5);
    return true;
  }

  public boolean validarPatronDuplicado(String idJugador, String nombrePatron) {
    Jugador jugador = this.obtenerJugador(idJugador);
    if (jugador == null) {
      return false;
    }
    Patron patron = jugador.obtenerTablero().obtenerPatron(nombrePatron);
    return patron != null && jugador.tienePatron(patron);
  }

  public boolean validarVictoria(String idJugador) {
    Jugador jugador = this.obtenerJugador(idJugador);
    if (jugador == null || this.hayGanador()
      || !jugador.tienePatron(Patron.CARTA_LLENA)
      || !jugador.cumplePatron(Patron.CARTA_LLENA)) {
      return false;
    }
    this.ganador = jugador;
    return true;
  }

  public Carta cantarSiguienteCarta() {
    Carta carta = this.mazo.cantarCarta();
    this.cartaActual = carta;
    if (this.mazo.estaVacio()) {
      this.establecerGanadorPorPuntos();
    }
    return carta;
  }

  public boolean quedanCartas() {
    return !this.mazo.estaVacio();
  }

  public int obtenerCartasRestantes() {
    return this.mazo.obtenerCartasRestantes();
  }

  private Jugador establecerGanadorPorPuntos() {
    if (this.ganador != null) {
      return this.ganador;
    }

    Jugador mejor = null;
    for (Jugador jugador : this.jugadores.values()) {
      if (mejor == null || jugador.obtenerPuntos() > mejor.obtenerPuntos()) {
        mejor = jugador;
      }
    }
    this.ganador = mejor;
    return mejor;
  }

  public Jugador obtenerGanador() {
    return this.ganador;
  }

  public boolean hayGanador() {
    return this.ganador != null;
  }
}

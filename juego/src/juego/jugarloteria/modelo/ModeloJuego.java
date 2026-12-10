package juego.jugarloteria.modelo;

import java.util.ArrayList;
import java.util.List;
import juego.jugarloteria.fachada.IFachada;
import juego.jugarloteria.observador.IObservador;

public class ModeloJuego implements IModelo {

  private final IFachada fachada;

  private final List<IObservador> observadores = new ArrayList<>();
  private final List<Jugador> jugadores = new ArrayList<>();

  private Carta cartaActual;
  private int numeroCartasRestantes;

  private Jugador ganador;
  private TipoMensaje tipoMensaje = TipoMensaje.NINGUNO;
  private Jugador jugadorMensaje;

  public ModeloJuego(IFachada fachada) {
    this.fachada = fachada;
  }

  public void establecerJugadores(List<Jugador> jugadores) {
    this.jugadores.clear();
    if (jugadores != null) {
      this.jugadores.addAll(jugadores);
    }
    this.notificarObservadores();
  }

  public void establecerCartasRestantes(int numeroCartasRestantes) {
    this.numeroCartasRestantes = Math.max(numeroCartasRestantes, 0);
    this.notificarObservadores();
  }

  public void establecerCartaActual(Carta carta) {
    this.cartaActual = carta;
    this.notificarObservadores();
  }

  public void establecerPuntaje(String idJugador, int puntos) {
    Jugador jugador = this.jugadores.stream()
      .filter(j -> j.obtenerNombre().equals(idJugador))
      .findFirst()
      .orElse(null);
    if (jugador != null) {
      jugador.establecerPuntaje(puntos);
    }
    this.notificarObservadores();
  }

  public void establecerGanador(String idJugador) {
    this.ganador = this.jugadores.stream()
      .filter(j -> j.obtenerNombre().equals(idJugador))
      .findFirst()
      .orElse(null);
    this.notificarObservadores();
  }

  public void establecerJugadorMensaje(String idJugador) {
    this.jugadorMensaje = this.jugadores.stream()
      .filter(j -> j.obtenerNombre().equals(idJugador))
      .findFirst()
      .orElse(null);
    this.notificarObservadores();
  }

  public void establecerTipoMensaje(TipoMensaje tipoMensaje) {
    this.tipoMensaje = tipoMensaje;
    this.notificarObservadores();
  }

  public void establecerMensaje(String idJugador, TipoMensaje tipoMensaje) {
    this.jugadorMensaje = this.jugadores.stream()
      .filter(j -> j.obtenerNombre().equals(idJugador))
      .findFirst()
      .orElse(null);
    this.tipoMensaje = tipoMensaje;
    this.notificarObservadores();
  }

  public void establecerCasillaMarcada(String idJugador, int fila, int columna) {
    Jugador jugador = this.jugadores.stream()
      .filter(j -> j.obtenerNombre().equals(idJugador))
      .findFirst()
      .orElse(null);
    if (jugador != null) {
      jugador.marcarCasilla(fila, columna);
    }
    this.notificarObservadores();
  }

  public void agregarPatron(String idJugador, Patron patron) {
    Jugador jugador = this.jugadores.stream()
      .filter(j -> j.obtenerNombre().equals(idJugador))
      .findFirst()
      .orElse(null);
    if (jugador != null && patron != null) {
      jugador.agregarPatron(patron);
    }
    this.notificarObservadores();
  }

  public void agregarObservador(IObservador observador) {
    this.observadores.add(observador);
  }

  public void eliminarObservador(IObservador observador) {
    this.observadores.remove(observador);
  }

  public void notificarObservadores() {
    for (IObservador observador : this.observadores) {
      observador.actualizarVista(this);
    }
  }

  @Override
  public List<Jugador> obtenerJugadores() {
    return List.copyOf(this.jugadores);
  }

  @Override
  public Carta obtenerCartaActual() {
    return this.cartaActual;
  }

  @Override
  public int obtenerCartasRestantes() {
    return this.numeroCartasRestantes;
  }

  @Override
  public Jugador obtenerGanador() {
    return this.ganador;
  }

  @Override
  public TipoMensaje obtenerTipoMensaje() {
    return this.tipoMensaje;
  }

  @Override
  public Jugador obtenerJugadorMensaje() {
    return this.jugadorMensaje;
  }

  @Override
  public Patron obtenerPatronSeleccionado() {
    if (this.jugadorMensaje == null) {
      return null;
    }

    List<Patron> patrones = this.jugadorMensaje.obtenerPatrones();

    return patrones.isEmpty() ? null : patrones.get(patrones.size() - 1);
  }

  public void seleccionarCasilla(Jugador jugador, int fila, int columna) {
    this.fachada.validarCasilla(jugador, fila, columna);
  }

  public void seleccionarPatron(Jugador jugador, Patron patron) {
    this.fachada.validarPatron(jugador, patron);
  }

  public void seleccionarVictoria(Jugador jugador) {
    this.fachada.validarVictoria(jugador);
  }
}

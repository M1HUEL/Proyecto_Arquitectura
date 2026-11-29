package juego.modelo;

import java.util.ArrayList;
import java.util.List;
import juego.fachada.IFachada;
import juego.observador.IObservador;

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
  }

  public void establecerCartasRestantes(int numeroCartasRestantes) {
    this.numeroCartasRestantes = Math.max(numeroCartasRestantes, 0);
  }

  public void establecerPuntaje(String idJugador, int puntos) {
    Jugador jugador = this.buscarJugador(idJugador);
    if (jugador != null) {
      jugador.establecerPuntaje(puntos);
    }
  }

  public void establecerGanador(String idJugador) {
    this.ganador = this.buscarJugador(idJugador);
  }

  public void establecerMensaje(String idJugador, TipoMensaje tipoMensaje) {
    this.jugadorMensaje = this.buscarJugador(idJugador);
    this.tipoMensaje = tipoMensaje;
  }

  private Jugador buscarJugador(String idJugador) {
    for (Jugador jugador : this.jugadores) {
      if (jugador.obtenerNombre().equals(idJugador)) {
        return jugador;
      }
    }
    return null;
  }

  public boolean tieneJugadores() {
    return !this.jugadores.isEmpty();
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

  public void gritarCarta(Carta carta, int numeroCartasRestantes) {
    if (carta == null) {
      return;
    }

    this.cartaActual = carta;
    this.numeroCartasRestantes = Math.max(numeroCartasRestantes, 0);
    this.tipoMensaje = TipoMensaje.NINGUNO;

    notificarObservadores();
  }

  public void seleccionarCasilla(Jugador jugador, int fila, int columna) {
    boolean casillaValida = this.fachada.validarCasilla(jugador, this.cartaActual, fila, columna);

    if (casillaValida) {
      jugador.seleccionarCasilla(fila, columna);
      jugador.establecerPuntaje(jugador.obtenerPuntaje() + 1);
    }

    notificarObservadores();
  }

  public void seleccionarPatron(Jugador jugador, Patron patron) {
    if (this.fachada.validarPatron(this.jugadores, jugador, patron)) {
      jugador.agregarPatron(patron);
      jugador.establecerPuntaje(jugador.obtenerPuntaje() + 5);
    }

    notificarObservadores();
  }

  public void seleccionarVictoria(Jugador jugador) {
    this.fachada.validarVictoria(jugador, this.ganador);
    notificarObservadores();
  }
}

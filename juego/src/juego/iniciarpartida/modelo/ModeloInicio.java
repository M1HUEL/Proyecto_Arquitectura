package juego.iniciarpartida.modelo;

import java.util.ArrayList;
import java.util.List;
import juego.iniciarpartida.fachada.IFachadaInicio;
import juego.iniciarpartida.observador.IObservadorInicio;

public class ModeloInicio implements IModeloInicio {

  private final IFachadaInicio fachada;
  private final Jugador jugador;

  private final List<IObservadorInicio> observadores = new ArrayList<>();
  private final List<Carta[][]> tableros = new ArrayList<>();
  private final List<Jugador> jugadores = new ArrayList<>();

  private TipoMensajeInicio tipoMensaje = TipoMensajeInicio.NINGUNO;
  private Jugador jugadorMensaje;
  private EstadoPartidaInicio estadoPartida = EstadoPartidaInicio.SELECCION;

  public ModeloInicio(IFachadaInicio fachada, Jugador jugador) {
    if (fachada == null) {
      throw new IllegalArgumentException("La fachada no puede ser nula");
    }
    if (jugador == null) {
      throw new IllegalArgumentException("El jugador no puede ser nulo");
    }
    this.fachada = fachada;
    this.jugador = jugador;
  }

  public void seleccionarTablero(int indiceTablero) {
    if (this.estadoPartida != EstadoPartidaInicio.SELECCION) {
      return;
    }
    this.fachada.validarTablero(this.jugador, indiceTablero);
  }

  public void seleccionarListo() {
    if (this.estadoPartida != EstadoPartidaInicio.SELECCION) {
      return;
    }
    this.fachada.confirmarListo(this.jugador);
  }

  public void suscribir(String host, int puerto) {
    this.fachada.suscribir(this.jugador.obtenerNombre(), host, puerto);
  }

  public void desuscribir() {
    this.fachada.desuscribir(this.jugador.obtenerNombre());
  }

  public void seleccionarSalir() {
    this.fachada.salir(this.jugador);
  }

  public void establecerTableros(List<Carta[][]> tableros) {
    this.tableros.clear();
    if (tableros != null) {
      for (Carta[][] tablero : tableros) {
        if (tablero != null && tablero.length > 0) {
          this.tableros.add(tablero);
        }
      }
    }
    this.notificarObservadores();
  }

  public void establecerJugadores(List<Jugador> jugadores) {
    this.jugadores.clear();
    if (jugadores != null) {
      for (Jugador jugador : jugadores) {
        if (jugador != null) {
          jugador.establecerEstado(EstadoJugadorInicio.ELIGIENDO);
          jugador.establecerTablero(-1);
          this.jugadores.add(jugador);
        }
      }
    }
    this.notificarObservadores();
  }

  public void establecerEstado(String idJugador, EstadoJugadorInicio estado) {
    EstadoJugadorInicio nuevo = estado == null ? EstadoJugadorInicio.ELIGIENDO : estado;
    for (Jugador jugador : this.jugadores) {
      if (jugador.obtenerNombre().equals(idJugador)) {
        jugador.establecerEstado(nuevo);
        break;
      }
    }
    this.notificarObservadores();
  }

  public void establecerTableroAsignado(String idJugador, int indiceTablero) {
    for (Jugador jugador : this.jugadores) {
      if (jugador.obtenerNombre().equals(idJugador)) {
        jugador.establecerTablero(indiceTablero);
        break;
      }
    }
    this.notificarObservadores();
  }

  public void establecerMensaje(String idJugador, TipoMensajeInicio tipoMensaje) {
    Jugador jugadorMensaje = null;
    if (idJugador != null) {
      for (Jugador jugador : this.jugadores) {
        if (jugador.obtenerNombre().equals(idJugador)) {
          jugadorMensaje = jugador;
          break;
        }
      }
    }
    this.jugadorMensaje = jugadorMensaje;
    this.tipoMensaje = tipoMensaje == null ? TipoMensajeInicio.NINGUNO : tipoMensaje;
    this.notificarObservadores();
  }

  public void establecerEstadoPartida(EstadoPartidaInicio estadoPartida) {
    this.estadoPartida = estadoPartida == null
      ? EstadoPartidaInicio.SELECCION
      : estadoPartida;
    if (this.estadoPartida == EstadoPartidaInicio.CANCELADA) {
      this.desuscribir();
    }
    this.notificarObservadores();
  }

  public void agregarObservador(IObservadorInicio observador) {
    this.observadores.add(observador);
  }

  public void eliminarObservador(IObservadorInicio observador) {
    this.observadores.remove(observador);
  }

  public void notificarObservadores() {
    for (IObservadorInicio observador : this.observadores) {
      observador.actualizarVista(this);
    }
  }

  @Override
  public List<Carta[][]> obtenerTableros() {
    return List.copyOf(this.tableros);
  }

  @Override
  public List<Jugador> obtenerJugadores() {
    return List.copyOf(this.jugadores);
  }

  @Override
  public Jugador obtenerJugadorLocal() {
    return this.jugador;
  }

  @Override
  public EstadoJugadorInicio obtenerEstado(String idJugador) {
    for (Jugador jugador : this.jugadores) {
      if (jugador.obtenerNombre().equals(idJugador)) {
        return jugador.obtenerEstado();
      }
    }
    return EstadoJugadorInicio.ELIGIENDO;
  }

  @Override
  public int obtenerTableroAsignado(String idJugador) {
    for (Jugador jugador : this.jugadores) {
      if (jugador.obtenerNombre().equals(idJugador)) {
        return jugador.obtenerTablero();
      }
    }
    return -1;
  }

  @Override
  public boolean estaListo(String idJugador) {
    return this.obtenerEstado(idJugador) == EstadoJugadorInicio.LISTO;
  }

  @Override
  public TipoMensajeInicio obtenerTipoMensaje() {
    return this.tipoMensaje;
  }

  @Override
  public Jugador obtenerJugadorMensaje() {
    return this.jugadorMensaje;
  }

  @Override
  public EstadoPartidaInicio obtenerEstadoPartida() {
    return this.estadoPartida;
  }
}

package dominio.negocios;

import dominio.negocios.modelo.Baraja;
import dominio.negocios.modelo.Carta;
import dominio.negocios.modelo.Jugador;
import dominio.negocios.modelo.Mazo;
import dominio.negocios.modelo.Partida;
import dominio.negocios.modelo.Tablero;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FachadaNegocios implements IFachadaNegocios {

  private final Partida partida;
  private final List<Tablero> tableros = new ArrayList<>();
  private final Map<String, Integer> asignaciones = new LinkedHashMap<>();
  private final Map<String, Boolean> listos = new LinkedHashMap<>();

  private boolean cancelada;
  private boolean iniciada;

  public FachadaNegocios(List<String> nombresJugadores) {
    this(nombresJugadores, nombresJugadores == null ? 0 : nombresJugadores.size());
  }

  public FachadaNegocios(List<String> nombresJugadores, int cantidadTableros) {
    Baraja baraja = new Baraja();
    List<Jugador> jugadores = new ArrayList<>();
    if (nombresJugadores != null) {
      for (String nombre : nombresJugadores) {
        Jugador jugador = new Jugador(nombre, nombre, baraja.crearTablero());
        jugadores.add(jugador);
        this.listos.put(jugador.obtenerId(), false);
      }
    }
    int total = Math.max(cantidadTableros, jugadores.size());
    for (int indice = 0; indice < total; indice++) {
      this.tableros.add(baraja.crearTablero());
    }
    this.partida = new Partida(baraja.crearMazo(), jugadores);
  }

  public FachadaNegocios(Mazo mazo, List<Jugador> jugadores) {
    this.partida = new Partida(mazo, jugadores);
    if (jugadores != null) {
      for (Jugador jugador : jugadores) {
        this.listos.put(jugador.obtenerId(), false);
        this.tableros.add(jugador.obtenerTablero());
      }
    }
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
  public List<Tablero> obtenerTableros() {
    return List.copyOf(this.tableros);
  }

  @Override
  public boolean seleccionarTablero(String idJugador, int indiceTablero) {
    if (this.cancelada || this.iniciada || this.jugadorPorId(idJugador) == null
      || indiceTablero < 0 || indiceTablero >= this.tableros.size()) {
      return false;
    }
    Integer anterior = this.asignaciones.get(idJugador);
    if (anterior != null && anterior == indiceTablero) {
      return true;
    }
    for (Map.Entry<String, Integer> asignacion : this.asignaciones.entrySet()) {
      if (!asignacion.getKey().equals(idJugador) && asignacion.getValue() == indiceTablero) {
        return false;
      }
    }
    this.asignaciones.put(idJugador, indiceTablero);
    this.jugadorPorId(idJugador).establecerTablero(this.tableros.get(indiceTablero));
    this.listos.put(idJugador, false);
    return true;
  }

  @Override
  public boolean confirmarListo(String idJugador) {
    if (this.cancelada || this.iniciada || !this.asignaciones.containsKey(idJugador)) {
      return false;
    }
    this.listos.put(idJugador, true);
    return true;
  }

  @Override
  public boolean salir(String idJugador) {
    if (this.cancelada || this.iniciada || this.jugadorPorId(idJugador) == null) {
      return false;
    }
    this.cancelada = true;
    this.asignaciones.clear();
    this.listos.clear();
    return true;
  }

  @Override
  public boolean todosListos() {
    List<Jugador> jugadores = this.partida.obtenerJugadores();
    if (jugadores.isEmpty()) {
      return false;
    }
    for (Jugador jugador : jugadores) {
      if (!Boolean.TRUE.equals(this.listos.get(jugador.obtenerId()))) {
        return false;
      }
    }
    return true;
  }

  @Override
  public void marcarIniciada() {
    this.iniciada = true;
  }

  @Override
  public int obtenerTableroAsignado(String idJugador) {
    return this.asignaciones.getOrDefault(idJugador, -1);
  }

  @Override
  public boolean estaListo(String idJugador) {
    return Boolean.TRUE.equals(this.listos.get(idJugador));
  }

  @Override
  public boolean estaCancelada() {
    return this.cancelada;
  }

  @Override
  public boolean estaIniciada() {
    return this.iniciada;
  }

  private Jugador jugadorPorId(String idJugador) {
    return this.partida.obtenerJugador(idJugador);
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

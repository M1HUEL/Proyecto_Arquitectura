package dominio.fachada;

import comun.dto.CartaDTO;
import comun.dto.CasillaValidadaDTO;
import comun.dto.DesuscripcionDTO;
import comun.dto.EstadoJugadorDTO;
import comun.dto.JugadorDTO;
import comun.dto.JugadorListoDTO;
import comun.dto.JugadorSalioDTO;
import comun.dto.PartidaCanceladaDTO;
import comun.dto.PartidaDTO;
import comun.dto.PartidaTerminadaDTO;
import comun.dto.PatronDuplicadoDTO;
import comun.dto.PatronValidadoDTO;
import comun.dto.SalirPartidaDTO;
import comun.dto.SeleccionTableroDTO;
import comun.dto.SuscripcionDTO;
import comun.dto.TableroAsignadoDTO;
import comun.dto.TableroInvalidoDTO;
import comun.dto.TablerosDisponiblesDTO;
import comun.dto.ValidarCasillaDTO;
import comun.dto.ValidarPatronDTO;
import comun.dto.ValidarVictoriaDTO;
import comun.dto.VictoriaValidadaDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import dominio.griton.IGriton;
import dominio.negocios.IFachadaNegocios;
import dominio.negocios.modelo.Carta;
import dominio.negocios.modelo.Jugador;
import dominio.negocios.modelo.Patron;
import dominio.negocios.modelo.Tablero;
import java.util.Arrays;
import java.util.List;
import red.api.IDispatcher;
import red.api.IReceptorExterno;
import serializador.ISerializador;

public class Fachada implements IFachada, IReceptorExterno {

  private static final List<Tema> TEMAS_DOMINIO = List.of(
    Tema.JUEGO_SELECCIONAR_TABLERO,
    Tema.JUEGO_CONFIRMAR_LISTO,
    Tema.JUEGO_SALIR_PARTIDA,
    Tema.JUEGO_VALIDAR_CASILLA,
    Tema.JUEGO_VALIDAR_PATRON,
    Tema.JUEGO_VALIDAR_VICTORIA,
    Tema.DOMINIO_FIN_CARTAS);

  private final IFachadaNegocios negocios;
  private final IGriton griton;
  private final IDispatcher dispatcher;
  private final ISerializador serializador;
  private final String hostBroker;
  private final int puertoBroker;

  public Fachada(IFachadaNegocios negocios, IDispatcher dispatcher, ISerializador serializador,
    String hostBroker, int puertoBroker) {
    this(negocios, null, dispatcher, serializador, hostBroker, puertoBroker);
  }

  public Fachada(IFachadaNegocios negocios, IGriton griton,
    IDispatcher dispatcher, ISerializador serializador, String hostBroker, int puertoBroker) {
    if (negocios == null) {
      throw new IllegalArgumentException("La fachada de negocios no puede ser nula");
    }
    if (dispatcher == null) {
      throw new IllegalArgumentException("El dispatcher no puede ser nulo");
    }
    if (serializador == null) {
      throw new IllegalArgumentException("El serializador no puede ser nulo");
    }
    if (hostBroker == null || hostBroker.isBlank()) {
      throw new IllegalArgumentException("El host del broker no puede estar vacío");
    }
    if (puertoBroker <= 0 || puertoBroker > 65535) {
      throw new IllegalArgumentException("El puerto del broker no es válido");
    }
    this.negocios = negocios;
    this.griton = griton;
    this.dispatcher = dispatcher;
    this.serializador = serializador;
    this.hostBroker = hostBroker;
    this.puertoBroker = puertoBroker;
  }

  @Override
  public void alRecibir(byte[] datos) {
    this.procesar(this.serializador.deserializar(datos, Evento.class));
  }

  @Override
  public void suscribir(String idSuscriptor, String host, int puerto) {
    for (Tema tema : TEMAS_DOMINIO) {
      this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
        this.serializador.serializar(new Evento(Tema.BROKER_SUSCRIBIR,
          new SuscripcionDTO(idSuscriptor + "-" + tema.name(), tema, host, puerto))));
    }
  }

  @Override
  public void desuscribir(String idSuscriptor) {
    for (Tema tema : TEMAS_DOMINIO) {
      this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
        this.serializador.serializar(new Evento(Tema.BROKER_DESUSCRIBIR,
          new DesuscripcionDTO(idSuscriptor + "-" + tema.name()))));
    }
  }

  @Override
  public void publicarEventoInicioPartida() {
    List<Jugador> jugadoresModelo = this.negocios.obtenerJugadores();
    if (jugadoresModelo.isEmpty()) {
      return;
    }
    List<CartaDTO> cartas = this.negocios.obtenerCartas().stream()
      .map(carta -> new CartaDTO(carta.obtenerNombre(), carta.obtenerImagen())).toList();
    List<JugadorDTO> jugadores = jugadoresModelo.stream()
      .map(jugador -> new JugadorDTO(jugador.obtenerId(), jugador.obtenerNombre())).toList();
    List<List<CartaDTO>> tableros = jugadoresModelo.stream()
      .map(jugador -> Arrays.stream(jugador.obtenerTablero().obtenerCartas())
        .flatMap(Arrays::stream)
        .map(carta -> new CartaDTO(carta.obtenerNombre(), carta.obtenerImagen()))
        .toList())
      .toList();
    Tablero tablero = jugadoresModelo.get(0).obtenerTablero();
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_INICIAR_PARTIDA,
        new PartidaDTO(cartas, jugadores, tablero.obtenerFilas(),
          tablero.obtenerColumnas(), tableros))));
  }

  public void publicarEventoSeleccionTableros() {
    List<Tablero> tablerosDisponibles = this.negocios.obtenerTableros();
    if (tablerosDisponibles.isEmpty()) {
      return;
    }
    List<List<CartaDTO>> tableros = tablerosDisponibles.stream()
      .map(tablero -> Arrays.stream(tablero.obtenerCartas())
        .flatMap(Arrays::stream)
        .map(carta -> new CartaDTO(carta.obtenerNombre(), carta.obtenerImagen()))
        .toList())
      .toList();
    List<JugadorDTO> jugadores = this.negocios.obtenerJugadores().stream()
      .map(jugador -> new JugadorDTO(jugador.obtenerId(), jugador.obtenerNombre()))
      .toList();
    Tablero primero = tablerosDisponibles.get(0);
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_TABLEROS_DISPONIBLES,
        new TablerosDisponiblesDTO(tableros, jugadores,
          primero.obtenerFilas(), primero.obtenerColumnas()))));
  }

  private void publicarEventoPartidaLista() {
    List<Jugador> jugadoresModelo = this.negocios.obtenerJugadores();
    if (jugadoresModelo.isEmpty()) {
      return;
    }
    List<CartaDTO> cartas = this.negocios.obtenerCartas().stream()
      .map(carta -> new CartaDTO(carta.obtenerNombre(), carta.obtenerImagen())).toList();
    List<JugadorDTO> jugadores = jugadoresModelo.stream()
      .map(jugador -> new JugadorDTO(jugador.obtenerId(), jugador.obtenerNombre())).toList();
    List<List<CartaDTO>> tableros = jugadoresModelo.stream()
      .map(jugador -> Arrays.stream(jugador.obtenerTablero().obtenerCartas())
        .flatMap(Arrays::stream)
        .map(carta -> new CartaDTO(carta.obtenerNombre(), carta.obtenerImagen()))
        .toList())
      .toList();
    Tablero tablero = jugadoresModelo.get(0).obtenerTablero();
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PARTIDA_LISTA,
        new PartidaDTO(cartas, jugadores, tablero.obtenerFilas(),
          tablero.obtenerColumnas(), tableros))));
  }

  @Override
  public void procesar(Evento evento) {
    switch (evento.tema()) {
      case JUEGO_SELECCIONAR_TABLERO -> {
        SeleccionTableroDTO solicitud = evento.contenido(SeleccionTableroDTO.class);
        boolean valido = this.negocios.seleccionarTablero(
          solicitud.idJugador(), solicitud.indiceTablero());
        if (valido) {
          this.publicarEventoTableroAsignado(solicitud, evento.idSolicitud());
        } else {
          this.publicarEventoTableroInvalido(solicitud, evento.idSolicitud());
        }
      }
      case JUEGO_CONFIRMAR_LISTO -> {
        JugadorListoDTO solicitud = evento.contenido(JugadorListoDTO.class);
        boolean valido = this.negocios.confirmarListo(solicitud.idJugador());
        this.publicarEventoEstadoJugador(solicitud.idJugador(),
          valido && this.negocios.estaListo(solicitud.idJugador()), evento.idSolicitud());
        if (this.negocios.todosListos()) {
          this.negocios.marcarIniciada();
          this.publicarEventoPartidaLista();
          this.publicarEventoInicioPartida();
          if (this.griton != null) {
            this.griton.iniciar();
          }
        }
      }
      case JUEGO_SALIR_PARTIDA -> {
        SalirPartidaDTO solicitud = evento.contenido(SalirPartidaDTO.class);
        if (this.negocios.salir(solicitud.idJugador())) {
          this.publicarEventoJugadorSalio(solicitud.idJugador());
          this.publicarEventoPartidaCancelada(solicitud.idJugador());
        }
      }
      case JUEGO_VALIDAR_CASILLA -> {
        ValidarCasillaDTO solicitud = evento.contenido(ValidarCasillaDTO.class);
        boolean valido = this.negocios.validarCasilla(solicitud.idJugador(), solicitud.fila(), solicitud.columna());
        if (valido) {
          int puntos = this.obtenerPuntos(solicitud.idJugador());
          this.publicarEventoCasillaValidada(solicitud, puntos, evento.idSolicitud());
        } else {
          this.publicarEventoCasillaInvalidada(solicitud, evento.idSolicitud());
        }
      }
      case JUEGO_VALIDAR_PATRON -> {
        ValidarPatronDTO solicitud = evento.contenido(ValidarPatronDTO.class);
        if (this.negocios.validarPatronDuplicado(solicitud.idJugador(), solicitud.nombrePatron())) {
          this.publicarEventoPatronDuplicado(solicitud, evento.idSolicitud());
        } else {
          boolean valido = this.negocios.validarPatron(solicitud.idJugador(), solicitud.nombrePatron());
          if (valido) {
            int puntos = this.obtenerPuntos(solicitud.idJugador());
            this.publicarEventoPatronValidado(solicitud, puntos, evento.idSolicitud());
          } else {
            this.publicarEventoPatronInvalidado(solicitud, evento.idSolicitud());
          }
        }
      }
      case JUEGO_VALIDAR_VICTORIA -> {
        ValidarVictoriaDTO solicitud = evento.contenido(ValidarVictoriaDTO.class);
        boolean valido = this.negocios.validarVictoria(solicitud.idJugador());
        if (valido) {
          this.publicarEventoVictoriaValidada(solicitud, evento.idSolicitud());
          this.publicarEventoFinPorVictoria(solicitud.idJugador());
        } else {
          String motivo = this.negocios.obtenerJugadores().stream()
            .filter(jugador -> jugador.obtenerId().equals(solicitud.idJugador()))
            .findFirst()
            .map(jugador -> {
              if (!jugador.tienePatron(Patron.CARTA_LLENA)) {
                return "sin_carta_llena";
              }
              if (!jugador.cumplePatron(Patron.CARTA_LLENA)) {
                return "tablero_incompleto";
              }
              return "victoria_invalida";
            })
            .orElse("victoria_invalida");
          this.publicarEventoVictoriaInvalidada(solicitud, motivo, evento.idSolicitud());
        }
      }
      case DOMINIO_FIN_CARTAS -> {
        Jugador ganador = this.negocios.obtenerGanador();
        String idGanador = ganador == null ? "" : ganador.obtenerId();
        this.publicarEventoFinPorCartas(idGanador);
      }
      default -> {
      }
    }
  }

  private void publicarEventoTableroAsignado(SeleccionTableroDTO solicitud, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_TABLERO_ASIGNADO,
        new TableroAsignadoDTO(solicitud.idJugador(), solicitud.indiceTablero()),
        idSolicitud)));
  }

  private void publicarEventoTableroInvalido(SeleccionTableroDTO solicitud, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_TABLERO_INVALIDO,
        new TableroInvalidoDTO(solicitud.idJugador(), solicitud.indiceTablero(),
          "tablero_no_disponible"),
        idSolicitud)));
  }

  private void publicarEventoEstadoJugador(String idJugador, boolean listo, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_ESTADO_JUGADOR,
        new EstadoJugadorDTO(idJugador, listo), idSolicitud)));
  }

  private void publicarEventoJugadorSalio(String idJugador) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_JUGADOR_SALIO,
        new JugadorSalioDTO(idJugador))));
  }

  private void publicarEventoPartidaCancelada(String idJugador) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PARTIDA_CANCELADA,
        new PartidaCanceladaDTO(idJugador, "jugador_salio"))));
  }

  private int obtenerPuntos(String idJugador) {
    return this.negocios.obtenerJugadores().stream()
      .filter(jugador -> jugador.obtenerId().equals(idJugador))
      .mapToInt(Jugador::obtenerPuntos)
      .findFirst()
      .orElse(0);
  }

  private void publicarEventoCasillaValidada(ValidarCasillaDTO solicitud, int puntos, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_CASILLA_VALIDADA,
        new CasillaValidadaDTO(solicitud, true, puntos),
        idSolicitud)));
  }

  private void publicarEventoCasillaInvalidada(ValidarCasillaDTO solicitud, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_CASILLA_INVALIDADA,
        new CasillaValidadaDTO(solicitud, false, 0),
        idSolicitud)));
  }

  private void publicarEventoPatronValidado(ValidarPatronDTO solicitud, int puntos, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PATRON_VALIDADO,
        new PatronValidadoDTO(solicitud, true, puntos),
        idSolicitud)));
  }

  private void publicarEventoPatronInvalidado(ValidarPatronDTO solicitud, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PATRON_INVALIDADO,
        new PatronValidadoDTO(solicitud, false, 0),
        idSolicitud)));
  }

  private void publicarEventoPatronDuplicado(ValidarPatronDTO solicitud, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PATRON_DUPLICADO,
        new PatronDuplicadoDTO(solicitud),
        idSolicitud)));
  }

  private void publicarEventoVictoriaValidada(ValidarVictoriaDTO solicitud, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_VICTORIA_VALIDADA,
        new VictoriaValidadaDTO(solicitud, true, "victoria"),
        idSolicitud)));
  }

  private void publicarEventoVictoriaInvalidada(ValidarVictoriaDTO solicitud, String motivo, String idSolicitud) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_VICTORIA_INVALIDADA,
        new VictoriaValidadaDTO(solicitud, false, motivo),
        idSolicitud)));
  }

  private void publicarEventoFinPorVictoria(String idJugador) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PARTIDA_TERMINADA,
        new PartidaTerminadaDTO(true, idJugador, "victoria"))));
  }

  private void publicarEventoFinPorCartas(String idGanador) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_PARTIDA_TERMINADA,
        new PartidaTerminadaDTO(true, idGanador, "cartas"))));
  }
}

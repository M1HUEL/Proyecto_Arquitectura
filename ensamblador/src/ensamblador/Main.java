package ensamblador;

import broker.Broker;
import broker.Suscriptor;
import comun.tema.Tema;
import dominio.griton.Griton;
import dominio.griton.IGriton;
import dominio.negocios.FachadaNegocios;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import juego.controlador.ControladorJuego;
import juego.fachada.FachadaJuego;
import juego.manejador.ManejadorSocket;
import juego.modelo.Jugador;
import juego.modelo.ModeloJuego;
import juego.vista.VistaJuego;
import red.envio.Dispatcher;
import red.envio.DispatcherFactory;
import red.recepcion.Receptor;
import serializador.Serializador;

public final class Main {

  private static final List<Tema> TEMAS_DOMINIO = List.of(
    Tema.JUEGO_VALIDAR_CASILLA,
    Tema.JUEGO_VALIDAR_PATRON,
    Tema.JUEGO_VALIDAR_VICTORIA,
    Tema.DOMINIO_FIN_CARTAS);

  private static final List<Tema> TEMAS_PARTIDA = List.of(
    Tema.DOMINIO_INICIAR_PARTIDA,
    Tema.DOMINIO_CANTAR_CARTA,
    Tema.DOMINIO_CASILLA_VALIDADA,
    Tema.DOMINIO_CASILLA_INVALIDADA,
    Tema.DOMINIO_PATRON_VALIDADO,
    Tema.DOMINIO_PATRON_INVALIDADO,
    Tema.DOMINIO_PATRON_DUPLICADO,
    Tema.DOMINIO_VICTORIA_VALIDADA,
    Tema.DOMINIO_VICTORIA_INVALIDADA,
    Tema.DOMINIO_PARTIDA_TERMINADA,
    Tema.DOMINIO_PARTIDA_TERMINADA_FIN_CARTAS);

  private Main() {
  }

  public static void main(String[] args) throws Exception {
    Configuracion configuracion = Configuracion.desde(args);

    switch (configuracion.modo()) {
      case "local" ->
        iniciarLocal(configuracion);
      case "broker" ->
        iniciarBroker(configuracion);
      case "dominio" ->
        iniciarDominio(configuracion);
      case "juego" ->
        iniciarJuego(configuracion);
      default -> {
        Configuracion.imprimirUso();
        return;
      }
    }
    esperar();
  }

  private static void iniciarLocal(Configuracion configuracion) {
    Broker broker = iniciarBroker(configuracion);

    int puertoJuego2 = configuracion.puertoJuego() + 2;
    registrarSuscriptoresJuego(broker, configuracion.hostJuego(), puertoJuego2, "juego-2-");

    iniciarJuego(configuracion);
    iniciarJuego(new Configuracion(
      "juego",
      configuracion.hostBroker(),
      configuracion.puertoBroker(),
      "",
      0,
      "",
      0,
      puertoJuego2,
      "Jugador 2",
      List.of("Jugador 2")));

    iniciarDominio(new Configuracion(
      "dominio",
      configuracion.hostBroker(),
      configuracion.puertoBroker(),
      "",
      0,
      "",
      0,
      configuracion.puertoDominio(),
      configuracion.nombreJugador(),
      configuracion.nombresJugadores()));

    System.out.println("Partida local lista: " + String.join(", ", configuracion.nombresJugadores()));
  }

  private static Broker iniciarBroker(Configuracion configuracion) {
    Serializador serializador = new Serializador();
    Dispatcher dispatcher = DispatcherFactory.crear();
    dispatcher.iniciar();

    Broker broker = new Broker(dispatcher, serializador);
    Receptor receptor = new Receptor();
    receptor.agregarReceptor(broker);
    receptor.iniciarConexion(configuracion.puertoBroker());

    registrarSuscriptoresDominio(broker, configuracion);
    registrarSuscriptoresJuego(broker, configuracion.hostJuego(), configuracion.puertoJuego(), "juego-1-");

    System.out.println("Broker escuchando en el puerto " + configuracion.puertoBroker());
    return broker;
  }

  private static void registrarSuscriptoresDominio(Broker broker, Configuracion configuracion) {
    for (Tema tema : TEMAS_DOMINIO) {
      broker.registrarSuscriptor(new Suscriptor("dominio-" + tema.name(), tema, configuracion.hostDominio(), configuracion.puertoDominio()));
    }
  }

  private static void registrarSuscriptoresJuego(
    Broker broker, String host, int puerto, String prefijo) {
    for (Tema tema : TEMAS_PARTIDA) {
      broker.registrarSuscriptor(new Suscriptor(prefijo + tema.name(), tema, host, puerto));
    }
  }

  private static void iniciarDominio(Configuracion configuracion) {
    Serializador serializador = new Serializador();
    Dispatcher dispatcher = DispatcherFactory.crear();
    dispatcher.iniciar();
    Receptor receptor = new Receptor();

    FachadaNegocios negocios = new FachadaNegocios(configuracion.nombresJugadores());
    dominio.fachada.Fachada fachada = new dominio.fachada.Fachada(negocios, dispatcher, serializador, configuracion.hostBroker(), configuracion.puertoBroker());

    receptor.agregarReceptor(fachada);
    receptor.iniciarConexion(configuracion.puertoLocal());

    IGriton griton = new Griton(negocios, dispatcher, serializador, configuracion.hostBroker(), configuracion.puertoBroker());
    griton.iniciar();

    fachada.publicarEventoInicioPartida();
    System.out.println("Dominio escuchando en el puerto " + configuracion.puertoLocal());
  }

  private static void iniciarJuego(Configuracion configuracion) {
    Serializador serializador = new Serializador();
    Dispatcher dispatcher = DispatcherFactory.crear();
    dispatcher.iniciar();
    Receptor receptor = new Receptor();

    FachadaJuego fachada = new FachadaJuego(dispatcher, serializador, configuracion.hostBroker(), configuracion.puertoBroker());
    ModeloJuego modelo = new ModeloJuego(fachada);
    Runnable alIniciar = () -> {
      ControladorJuego controlador = new ControladorJuego(modelo);
      Jugador jugadorLocal = jugadorLocal(modelo, configuracion.nombreJugador());
      VistaJuego vista = new VistaJuego(modelo, controlador, jugadorLocal);
      modelo.agregarObservador(vista);
      modelo.notificarObservadores();
    };

    ManejadorSocket socket = new ManejadorSocket(modelo, serializador, alIniciar);

    receptor.agregarReceptor(fachada);
    receptor.agregarReceptor(socket);
    receptor.iniciarConexion(configuracion.puertoLocal());

    System.out.println("Juego escuchando en el puerto " + configuracion.puertoLocal() + "; esperando iniciar partida del dominio");
  }

  private static Jugador jugadorLocal(ModeloJuego modelo, String nombre) {
    return modelo.obtenerJugadores().stream()
      .filter(jugador -> jugador.obtenerNombre().equals(nombre))
      .findFirst()
      .orElse(modelo.obtenerJugadores().get(0));
  }

  private static void esperar() throws InterruptedException {
    new CountDownLatch(1).await();
  }
}

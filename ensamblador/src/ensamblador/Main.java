package ensamblador;

import broker.Broker;
import comun.tema.Tema;
import dominio.griton.Griton;
import dominio.griton.IGriton;
import dominio.negocios.FachadaNegocios;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import juego.jugarloteria.controlador.ControladorJuego;
import juego.jugarloteria.fachada.FachadaJuego;
import juego.iniciarpartida.controlador.ControladorInicio;
import juego.iniciarpartida.fachada.FachadaInicio;
import juego.iniciarpartida.manejador.ManejadorInicio;
import juego.iniciarpartida.modelo.ModeloInicio;
import juego.iniciarpartida.vista.VistaInicio;
import juego.jugarloteria.manejador.ManejadorSocket;
import juego.jugarloteria.modelo.Jugador;
import juego.jugarloteria.modelo.ModeloJuego;
import juego.jugarloteria.vista.VistaJuego;
import red.envio.Dispatcher;
import red.envio.DispatcherFactory;
import red.recepcion.Receptor;
import serializador.Serializador;

public final class Main {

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
    iniciarBroker(configuracion);

    int puertoJuego2 = configuracion.puertoJuego() + 2;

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

    System.out.println("Broker escuchando en el puerto " + configuracion.puertoBroker());
    return broker;
  }

  private static void iniciarDominio(Configuracion configuracion) {
    Serializador serializador = new Serializador();
    Dispatcher dispatcher = DispatcherFactory.crear();
    dispatcher.iniciar();
    Receptor receptor = new Receptor();

    FachadaNegocios negocios = new FachadaNegocios(configuracion.nombresJugadores(), 4);
    IGriton griton = new Griton(negocios, dispatcher, serializador, configuracion.hostBroker(), configuracion.puertoBroker());
    dominio.fachada.Fachada fachada = new dominio.fachada.Fachada(
      negocios, griton, dispatcher, serializador,
      configuracion.hostBroker(), configuracion.puertoBroker());

    receptor.agregarReceptor(fachada);
    receptor.iniciarConexion(configuracion.puertoLocal());

    fachada.suscribir("dominio", "localhost", configuracion.puertoLocal());
    fachada.publicarEventoSeleccionTableros();
    System.out.println("Dominio escuchando en el puerto " + configuracion.puertoLocal()
      + "; esperando que todos elijan tablero");
  }

  private static void iniciarJuego(Configuracion configuracion) {
    Serializador serializador = new Serializador();
    Dispatcher dispatcher = DispatcherFactory.crear();
    dispatcher.iniciar();
    Receptor receptor = new Receptor();

    juego.iniciarpartida.modelo.Jugador jugadorSeleccion
      = new juego.iniciarpartida.modelo.Jugador(configuracion.nombreJugador());
    FachadaInicio fachadaInicio = new FachadaInicio(dispatcher, serializador,
      configuracion.hostBroker(), configuracion.puertoBroker());
    ModeloInicio modeloInicio = new ModeloInicio(fachadaInicio, jugadorSeleccion);
    ControladorInicio controladorInicio = new ControladorInicio(modeloInicio);
    ManejadorInicio manejadorInicio = new ManejadorInicio(modeloInicio, serializador);
    VistaInicio vistaInicio = new VistaInicio(modeloInicio, controladorInicio, jugadorSeleccion);
    modeloInicio.agregarObservador(vistaInicio);

    FachadaJuego fachada = new FachadaJuego(dispatcher, serializador,
      configuracion.hostBroker(), configuracion.puertoBroker());
    ModeloJuego modelo = new ModeloJuego(fachada);
    AtomicBoolean juegoIniciado = new AtomicBoolean(false);
    Runnable alIniciarJuego = () -> {
      if (!juegoIniciado.compareAndSet(false, true)) {
        return;
      }
      vistaInicio.dispose();
      ControladorJuego controlador = new ControladorJuego(modelo);
      Jugador jugadorLocal = jugadorLocal(modelo, configuracion.nombreJugador());
      VistaJuego vista = new VistaJuego(modelo, controlador, jugadorLocal);
      modelo.agregarObservador(vista);
      modelo.notificarObservadores();
    };

    ManejadorSocket socket = new ManejadorSocket(modelo, serializador, alIniciarJuego);

    receptor.agregarReceptor(datos -> {
      if (juegoIniciado.get()) {
        socket.alRecibir(datos);
        return;
      }
      manejadorInicio.alRecibir(datos);
      socket.alRecibir(datos);
    });
    receptor.iniciarConexion(configuracion.puertoLocal());

    modeloInicio.suscribir("localhost", configuracion.puertoLocal());

    System.out.println("Juego escuchando en el puerto " + configuracion.puertoLocal()
      + "; esperando tableros del dominio");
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

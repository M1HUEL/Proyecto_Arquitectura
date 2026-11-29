package dominio.griton;

import comun.dto.CartaDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import dominio.negocios.IFachadaNegocios;
import dominio.negocios.modelo.Carta;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import red.api.IDispatcher;
import serializador.ISerializador;

public class Griton implements IGriton {

  private static final long INTERVALO_CANTAR_MILISEGUNDOS = 1000L;

  private final IFachadaNegocios negocios;
  private final IDispatcher dispatcher;
  private final ISerializador serializador;
  private final String hostBroker;
  private final int puertoBroker;

  private volatile ScheduledExecutorService planificador;
  private volatile boolean activo;

  public Griton(IFachadaNegocios negocios, IDispatcher dispatcher, ISerializador serializador, String hostBroker, int puertoBroker) {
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
    this.dispatcher = dispatcher;
    this.serializador = serializador;
    this.hostBroker = hostBroker;
    this.puertoBroker = puertoBroker;
  }

  @Override
  public synchronized void iniciar() {
    if (this.activo) {
      return;
    }

    ScheduledExecutorService nuevo = Executors.newSingleThreadScheduledExecutor(tarea -> {
      Thread hilo = new Thread(tarea, "griton");
      hilo.setDaemon(true);
      return hilo;
    });

    this.planificador = nuevo;
    this.activo = true;
    nuevo.scheduleAtFixedRate(this::cantarCarta, 0, INTERVALO_CANTAR_MILISEGUNDOS, TimeUnit.MILLISECONDS);
  }

  @Override
  public synchronized void detener() {
    ScheduledExecutorService actual = this.planificador;
    this.activo = false;
    this.planificador = null;
    if (actual != null) {
      actual.shutdownNow();
    }
  }

  @Override
  public boolean estaActivo() {
    return this.activo;
  }

  private void cantarCarta() {
    try {
      Carta carta = this.negocios.cantarSiguienteCarta();
      int restantes = this.negocios.obtenerCartasRestantes();
      this.publicarEventoCartaCantada(carta, restantes);

      if (restantes == 0) {
        this.publicarEventoMazoAgotado();
        this.detener();
      }
    } catch (RuntimeException error) {
      System.err.println("El gritón no pudo cantar: " + error.getMessage());
    }
  }

  private void publicarEventoCartaCantada(Carta carta, int restantes) {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_CANTAR_CARTA,
        new CartaDTO(carta.obtenerNombre(), carta.obtenerImagen(), restantes))));
  }

  private void publicarEventoMazoAgotado() {
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(new Evento(Tema.DOMINIO_FIN_CARTAS, "")));
  }
}

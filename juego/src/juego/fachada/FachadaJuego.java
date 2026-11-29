package juego.fachada;

import comun.dto.CasillaValidadaDTO;
import comun.dto.PatronValidadoDTO;
import comun.dto.ValidarCasillaDTO;
import comun.dto.ValidarPatronDTO;
import comun.dto.ValidarVictoriaDTO;
import comun.dto.VictoriaValidadaDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import juego.modelo.Carta;
import juego.modelo.Jugador;
import juego.modelo.Patron;
import red.api.IDispatcher;
import red.api.IReceptorExterno;
import serializador.ISerializador;

public class FachadaJuego implements IFachada, IReceptorExterno {

  private final IDispatcher dispatcher;
  private final ISerializador serializador;
  private final String hostBroker;
  private final int puertoBroker;
  private final Map<String, CompletableFuture<Boolean>> pendientes = new ConcurrentHashMap<>();

  public FachadaJuego(IDispatcher dispatcher, ISerializador serializador,
    String hostBroker, int puertoBroker) {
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
    this.dispatcher = dispatcher;
    this.serializador = serializador;
    this.hostBroker = hostBroker;
    this.puertoBroker = puertoBroker;
  }

  @Override
  public boolean validarCasilla(Jugador jugador, Carta cartaGritada, int fila, int columna) {
    Evento evento = new Evento(Tema.JUEGO_VALIDAR_CASILLA, new ValidarCasillaDTO(jugador.obtenerNombre(), fila, columna), UUID.randomUUID().toString());
    CompletableFuture<Boolean> espera = new CompletableFuture<>();
    this.pendientes.put(evento.idSolicitud(), espera);
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker, this.serializador.serializar(evento));
    try {
      return espera.get(3, TimeUnit.SECONDS);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
      return false;
    } catch (ExecutionException | TimeoutException error) {
      return false;
    }
  }

  @Override
  public boolean validarPatron(List<Jugador> jugadores, Jugador jugador, Patron patron) {
    Evento evento = new Evento(Tema.JUEGO_VALIDAR_PATRON, new ValidarPatronDTO(jugador.obtenerNombre(), patron.obtenerNombre()), UUID.randomUUID().toString());
    CompletableFuture<Boolean> espera = new CompletableFuture<>();
    this.pendientes.put(evento.idSolicitud(), espera);
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker, this.serializador.serializar(evento));
    try {
      return espera.get(3, TimeUnit.SECONDS);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
      return false;
    } catch (ExecutionException | TimeoutException error) {
      return false;
    }
  }

  @Override
  public boolean validarVictoria(Jugador jugador, Jugador ganador) {
    Evento evento = new Evento(Tema.JUEGO_VALIDAR_VICTORIA, new ValidarVictoriaDTO(jugador.obtenerNombre()), UUID.randomUUID().toString());
    CompletableFuture<Boolean> espera = new CompletableFuture<>();
    this.pendientes.put(evento.idSolicitud(), espera);
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker, this.serializador.serializar(evento));
    try {
      return espera.get(3, TimeUnit.SECONDS);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
      return false;
    } catch (ExecutionException | TimeoutException error) {
      return false;
    }
  }

  @Override
  public void alRecibir(byte[] datos) {
    Evento evento = this.serializador.deserializar(datos, Evento.class);
    CompletableFuture<Boolean> espera = this.pendientes.remove(evento.idSolicitud());
    if (espera == null) {
      return;
    }
    boolean valido = switch (evento.tema()) {
      case DOMINIO_CASILLA_VALIDADA, DOMINIO_CASILLA_INVALIDADA ->
        evento.contenido(CasillaValidadaDTO.class).valido();
      case DOMINIO_PATRON_VALIDADO, DOMINIO_PATRON_INVALIDADO ->
        evento.contenido(PatronValidadoDTO.class).valido();
      case DOMINIO_PATRON_DUPLICADO ->
        false;
      case DOMINIO_VICTORIA_VALIDADA, DOMINIO_VICTORIA_INVALIDADA ->
        evento.contenido(VictoriaValidadaDTO.class).valido();
      default ->
        false;
    };
    espera.complete(valido);
  }
}

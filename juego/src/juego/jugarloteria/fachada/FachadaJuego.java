package juego.jugarloteria.fachada;

import comun.dto.ValidarCasillaDTO;
import comun.dto.ValidarPatronDTO;
import comun.dto.ValidarVictoriaDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import java.util.UUID;
import juego.jugarloteria.modelo.Jugador;
import juego.jugarloteria.modelo.Patron;
import red.api.IDispatcher;
import serializador.ISerializador;

public class FachadaJuego implements IFachada {

  private final IDispatcher dispatcher;
  private final ISerializador serializador;
  private final String hostBroker;
  private final int puertoBroker;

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
  public void validarCasilla(Jugador jugador, int fila, int columna) {
    Evento evento = new Evento(Tema.JUEGO_VALIDAR_CASILLA, new ValidarCasillaDTO(jugador.obtenerNombre(), fila, columna), UUID.randomUUID().toString());
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker, this.serializador.serializar(evento));
  }

  @Override
  public void validarPatron(Jugador jugador, Patron patron) {
    Evento evento = new Evento(Tema.JUEGO_VALIDAR_PATRON, new ValidarPatronDTO(jugador.obtenerNombre(), patron.obtenerNombre()), UUID.randomUUID().toString());
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker, this.serializador.serializar(evento));
  }

  @Override
  public void validarVictoria(Jugador jugador) {
    Evento evento = new Evento(Tema.JUEGO_VALIDAR_VICTORIA, new ValidarVictoriaDTO(jugador.obtenerNombre()), UUID.randomUUID().toString());
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker, this.serializador.serializar(evento));
  }
}

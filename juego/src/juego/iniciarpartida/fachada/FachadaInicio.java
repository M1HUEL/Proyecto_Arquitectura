package juego.iniciarpartida.fachada;

import comun.dto.JugadorListoDTO;
import comun.dto.SalirPartidaDTO;
import comun.dto.SeleccionTableroDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import java.io.Serializable;
import java.util.UUID;
import juego.iniciarpartida.modelo.Jugador;
import red.api.IDispatcher;
import serializador.ISerializador;

public class FachadaInicio implements IFachadaInicio {

  private final IDispatcher dispatcher;
  private final ISerializador serializador;
  private final String hostBroker;
  private final int puertoBroker;

  public FachadaInicio(IDispatcher dispatcher, ISerializador serializador,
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
  public void validarTablero(Jugador jugador, int indiceTablero) {
    this.enviar(Tema.JUEGO_SELECCIONAR_TABLERO,
      new SeleccionTableroDTO(jugador.obtenerNombre(), indiceTablero));
  }

  @Override
  public void confirmarListo(Jugador jugador) {
    this.enviar(Tema.JUEGO_CONFIRMAR_LISTO,
      new JugadorListoDTO(jugador.obtenerNombre()));
  }

  @Override
  public void salir(Jugador jugador) {
    this.enviar(Tema.JUEGO_SALIR_PARTIDA,
      new SalirPartidaDTO(jugador.obtenerNombre()));
  }

  private void enviar(Tema tema, Serializable contenido) {
    Evento evento = new Evento(tema, contenido, UUID.randomUUID().toString());
    this.dispatcher.enviar(this.hostBroker, this.puertoBroker,
      this.serializador.serializar(evento));
  }
}

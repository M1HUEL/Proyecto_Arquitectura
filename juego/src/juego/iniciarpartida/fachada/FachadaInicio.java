package juego.iniciarpartida.fachada;

import comun.dto.DesuscripcionDTO;
import comun.dto.JugadorListoDTO;
import comun.dto.SalirPartidaDTO;
import comun.dto.SeleccionTableroDTO;
import comun.dto.SuscripcionDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;
import juego.iniciarpartida.modelo.Jugador;
import red.api.IDispatcher;
import serializador.ISerializador;

public class FachadaInicio implements IFachadaInicio {

  private static final List<Tema> TEMAS_PARTIDA = List.of(
    Tema.DOMINIO_TABLEROS_DISPONIBLES,
    Tema.DOMINIO_TABLERO_ASIGNADO,
    Tema.DOMINIO_TABLERO_INVALIDO,
    Tema.DOMINIO_ESTADO_JUGADOR,
    Tema.DOMINIO_JUGADOR_SALIO,
    Tema.DOMINIO_PARTIDA_CANCELADA,
    Tema.DOMINIO_PARTIDA_LISTA,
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
  public void suscribir(String idSuscriptor, String host, int puerto) {
    for (Tema tema : TEMAS_PARTIDA) {
      this.enviar(Tema.BROKER_SUSCRIBIR,
        new SuscripcionDTO(idSuscriptor + "-" + tema.name(), tema, host, puerto));
    }
  }

  @Override
  public void desuscribir(String idSuscriptor) {
    for (Tema tema : TEMAS_PARTIDA) {
      this.enviar(Tema.BROKER_DESUSCRIBIR,
        new DesuscripcionDTO(idSuscriptor + "-" + tema.name()));
    }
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

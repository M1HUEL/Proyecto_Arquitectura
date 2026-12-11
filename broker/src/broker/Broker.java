package broker;

import comun.dto.DesuscripcionDTO;
import comun.dto.SuscripcionDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import java.util.Collection;
import red.api.IDispatcher;
import red.api.IReceptorExterno;
import serializador.ISerializador;
import serializador.Serializador;

public class Broker implements IReceptorExterno {

  private final GestorSuscriptores suscriptores = new GestorSuscriptores();
  private final IDispatcher dispatcher;
  private final ISerializador serializador;

  public Broker(IDispatcher dispatcher) {
    this(dispatcher, new Serializador());
  }

  public Broker(IDispatcher dispatcher, ISerializador serializador) {
    if (dispatcher == null) {
      throw new IllegalArgumentException("El dispatcher no puede ser nulo");
    }
    if (serializador == null) {
      throw new IllegalArgumentException("El serializador no puede ser nulo");
    }
    this.dispatcher = dispatcher;
    this.serializador = serializador;
  }

  public void registrarSuscriptor(Suscriptor suscriptor) {
    this.suscriptores.agregarSuscriptor(suscriptor);
  }

  public void eliminarSuscriptor(String id) {
    this.suscriptores.eliminarSuscriptor(id);
  }

  public Collection<Suscriptor> obtenerSuscriptores() {
    return this.suscriptores.obtenerSuscriptores();
  }

  public Collection<Suscriptor> obtenerSuscriptoresPorTema(comun.tema.Tema tema) {
    return this.suscriptores.obtenerSuscriptoresPorTema(tema);
  }

  public void publicar(Evento evento) {
    if (evento == null) {
      throw new IllegalArgumentException("El evento no puede ser nulo");
    }
    byte[] datos = this.serializador.serializar(evento);
    for (Suscriptor suscriptor : this.suscriptores.obtenerSuscriptoresPorTema(evento.tema())) {
      try {
        this.dispatcher.enviar(suscriptor.obtenerHost(), suscriptor.obtenerPuerto(), datos);
      } catch (RuntimeException error) {
        System.err.println("No se pudo entregar a " + suscriptor.obtenerId() + ": " + error.getMessage());
      }
    }
  }

  @Override
  public void alRecibir(byte[] datos) {
    Evento evento = this.serializador.deserializar(datos, Evento.class);
    if (evento.tema() == Tema.BROKER_SUSCRIBIR) {
      SuscripcionDTO solicitud = evento.contenido(SuscripcionDTO.class);
      this.registrarSuscriptor(new Suscriptor(
        solicitud.idSuscriptor(), solicitud.tema(),
        solicitud.host(), solicitud.puerto()));
      return;
    }
    if (evento.tema() == Tema.BROKER_DESUSCRIBIR) {
      DesuscripcionDTO solicitud = evento.contenido(DesuscripcionDTO.class);
      this.eliminarSuscriptor(solicitud.idSuscriptor());
      return;
    }
    this.publicar(evento);
  }
}

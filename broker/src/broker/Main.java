package broker;

import comun.dto.CartaDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import red.api.IDispatcher;
import serializador.ISerializador;
import serializador.Serializador;

public class Main {

  public static void main(String[] args) {
    ISerializador serializador = new Serializador();
    IDispatcher dispatcher = (host, puerto, datos) -> {
      Evento evento = serializador.deserializar(datos, Evento.class);
      System.out.println("Entregado a " + host + ":" + puerto + " [" + evento.tema().getNombre() + "] " + evento.contenido());
    };

    Broker broker = new Broker(dispatcher, serializador);
    broker.registrarSuscriptor(new Suscriptor("jugador-1", Tema.DOMINIO_CANTAR_CARTA, "localhost", 9002));
    broker.registrarSuscriptor(new Suscriptor("jugador-2", Tema.DOMINIO_CANTAR_CARTA, "localhost", 9003));

    broker.publicar(new Evento(Tema.DOMINIO_CANTAR_CARTA, new CartaDTO("El Sol", "sol.png", 40)));

    byte[] datos = serializador.serializar(new Evento(Tema.DOMINIO_CANTAR_CARTA, new CartaDTO("La Muerte", "muerte.png", 39)));
    broker.alRecibir(datos);
  }
}

package dominio.fachada;

import comun.evento.Evento;

public interface IFachada {

  void procesar(Evento evento);

  void suscribir(String idSuscriptor, String host, int puerto);

  void desuscribir(String idSuscriptor);

  void publicarEventoInicioPartida();
}

package dominio.fachada;

import comun.evento.Evento;

public interface IFachada {

  void procesar(Evento evento);

  void publicarEventoInicioPartida();
}

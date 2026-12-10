package juego.partida.observador;

import juego.partida.modelo.IModelo;

public interface IObservador {

  void actualizarVista(IModelo modelo);
}

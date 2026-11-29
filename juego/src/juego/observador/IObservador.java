package juego.observador;

import juego.modelo.IModelo;

public interface IObservador {

  void actualizarVista(IModelo modelo);
}

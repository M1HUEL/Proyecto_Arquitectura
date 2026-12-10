package juego.jugarloteria.observador;

import juego.jugarloteria.modelo.IModelo;

public interface IObservador {

  void actualizarVista(IModelo modelo);
}

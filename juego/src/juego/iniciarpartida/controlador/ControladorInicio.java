package juego.iniciarpartida.controlador;

import juego.iniciarpartida.modelo.ModeloInicio;

public class ControladorInicio {

  private final ModeloInicio modelo;

  public ControladorInicio(ModeloInicio modelo) {
    if (modelo == null) {
      throw new IllegalArgumentException("El modelo no puede ser nulo");
    }
    this.modelo = modelo;
  }

  public void seleccionarTablero(int indiceTablero) {
    this.modelo.seleccionarTablero(indiceTablero);
  }

  public void seleccionarListo() {
    this.modelo.seleccionarListo();
  }

  public void seleccionarSalir() {
    this.modelo.seleccionarSalir();
  }
}

package dominio.negocios.modelo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class Mazo {

  private final List<Carta> catalogo;
  private final Deque<Carta> cartas;

  public Mazo(List<Carta> cartas) {
    this.catalogo = cartas == null ? List.of() : List.copyOf(cartas);
    this.cartas = new ArrayDeque<>(this.catalogo);
  }

  public List<Carta> obtenerCartas() {
    return this.catalogo;
  }

  public Carta cantarCarta() {
    return this.cartas.pollFirst();
  }

  public boolean estaVacio() {
    return this.cartas.isEmpty();
  }

  public int obtenerCartasRestantes() {
    return this.cartas.size();
  }
}

package dominio.negocios.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Baraja {

  private static final List<String> NOMBRES_CARTAS = List.of(
    "El Sol",
    "La Luna",
    "El Mundo",
    "El Caballo",
    "La Sirena",
    "El Catrín",
    "El Diablo",
    "El Sombrero",
    "La Estrella",
    "El Cielo",
    "El Conde",
    "La Calle",
    "El Muñeco",
    "El Pescado",
    "El Cotorro",
    "La Bandera",
    "El Árbol",
    "El Puente",
    "La Dama",
    "El Soldado",
    "La Guitarra",
    "El Carro",
    "La Hostia",
    "El Violín",
    "La Escalera",
    "La Botella",
    "El Barril",
    "La Cruz",
    "El Reloj",
    "La Corona",
    "El Aro",
    "El Búho",
    "El Copero",
    "El Data",
    "El Pino",
    "El Tigre",
    "La Garza",
    "La Bellota",
    "El Venado",
    "El Ratoncito",
    "El Conejo",
    "La Cubeta",
    "El Cerro",
    "La Campana",
    "El Candado",
    "El Almendro",
    "La Ardilla",
    "El Mango",
    "La Paragua",
    "La Nopalera",
    "El Plátano",
    "El Florero",
    "La Muerte",
    "El Grillo");

  private static final int FILAS = 4;
  private static final int COLUMNAS = 4;

  private final List<Carta> cartas;

  public Baraja() {
    this.cartas = NOMBRES_CARTAS.stream()
      .map(nombre -> new Carta(nombre, ""))
      .toList();
  }

  public List<Carta> obtenerCartas() {
    return this.cartas;
  }

  public Mazo crearMazo() {
    List<Carta> barajadas = new ArrayList<>(this.cartas);
    Collections.shuffle(barajadas);
    return new Mazo(barajadas);
  }

  public Tablero crearTablero() {
    List<Carta> disponibles = new ArrayList<>(this.cartas);
    Collections.shuffle(disponibles);
    Carta[][] cartasTablero = new Carta[FILAS][COLUMNAS];
    for (int fila = 0; fila < FILAS; fila++) {
      for (int columna = 0; columna < COLUMNAS; columna++) {
        cartasTablero[fila][columna] = disponibles.get(fila * COLUMNAS + columna);
      }
    }
    return new Tablero(cartasTablero);
  }
}

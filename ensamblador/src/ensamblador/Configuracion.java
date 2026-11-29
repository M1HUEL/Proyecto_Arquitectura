package ensamblador;

import java.util.List;

public record Configuracion(
  String modo,
  String hostBroker,
  int puertoBroker,
  String hostDominio,
  int puertoDominio,
  String hostJuego,
  int puertoJuego,
  int puertoLocal,
  String nombreJugador,
  List<String> nombresJugadores) {

  public static Configuracion desde(String[] args) {
    String modo = args.length > 0 ? args[0] : "local";
    String hostBroker = texto(args, 1, "localhost");
    int puertoBroker = entero(args, 2, 9000);

    return switch (modo) {
      case "local" ->
        new Configuracion(
        modo,
        hostBroker,
        puertoBroker,
        "localhost",
        entero(args, 3, 9001),
        "localhost",
        entero(args, 4, 9002),
        entero(args, 4, 9002),
        "Jugador 1",
        List.of("Jugador 1", "Jugador 2"));
      case "broker" ->
        new Configuracion(
        modo,
        hostBroker,
        puertoBroker,
        texto(args, 3, "localhost"),
        entero(args, 4, 9001),
        texto(args, 5, "localhost"),
        entero(args, 6, 9002),
        puertoBroker,
        "Jugador 1",
        List.of("Jugador 1", "Jugador 2"));
      case "dominio" -> {
        List<String> nombres = nombres(texto(args, 4, "Jugador 1,Jugador 2"));
        yield new Configuracion(
        modo,
        hostBroker,
        puertoBroker,
        "",
        0,
        "",
        0,
        entero(args, 3, 9001),
        nombres.get(0),
        nombres);
      }
      case "juego" -> {
        String nombre = texto(args, 4, "Jugador 1");
        yield new Configuracion(
        modo,
        hostBroker,
        puertoBroker,
        "",
        0,
        "",
        0,
        entero(args, 3, 9002),
        nombre,
        List.of(nombre));
      }
      default ->
        new Configuracion(
        modo, hostBroker, puertoBroker, "", 0, "", 0, 0, "", List.of());
    };
  }

  private static List<String> nombres(String texto) {
    if (texto == null || texto.isBlank()) {
      return List.of("Jugador 1", "Jugador 2");
    }
    return List.of(texto.split("\\s*,\\s*"));
  }

  private static String texto(String[] args, int indice, String valorPorDefecto) {
    return args.length > indice ? args[indice] : valorPorDefecto;
  }

  private static int entero(String[] args, int indice, int valorPorDefecto) {
    if (args.length <= indice) {
      return valorPorDefecto;
    }
    try {
      return Integer.parseInt(args[indice]);
    } catch (NumberFormatException error) {
      return valorPorDefecto;
    }
  }

  public static void imprimirUso() {
    System.out.println("Sin argumentos inicia broker, dominio y 2 juegos en el mismo proceso.");
    System.out.println("Uso:");
    System.out.println("  local   [hostBroker] [puertoBroker] [puertoDominio] [puertoJuego1]");
    System.out.println("  broker  [hostBroker] [puertoBroker] [hostDominio] [puertoDominio] [hostJuego] [puertoJuego]");
    System.out.println("  dominio [hostBroker] [puertoBroker] [puertoLocal] [nombresJugadores separados por coma]");
    System.out.println("  juego   [hostBroker] [puertoBroker] [puertoLocal] [nombreJugador]");
  }
}

package red.envio;

public final class DispatcherFactory {

  private DispatcherFactory() {
    // ...
  }

  public static Dispatcher crear() {
    Dispatcher dispatcher = new Dispatcher();
    dispatcher.agregarObservador(new ClienteTCP());
    return dispatcher;
  }
}

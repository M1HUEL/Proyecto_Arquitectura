package red.envio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import red.api.IDispatcher;
import red.observadores.ObservadorDispatcher;

public class Dispatcher implements IDispatcher {

  private record Sobre(String host, int puerto, byte[] datos) {

  }

  private final BlockingQueue<Sobre> cola = new LinkedBlockingQueue<>();
  private final List<ObservadorDispatcher> observadores = new CopyOnWriteArrayList<>();
  private volatile Thread hilo;

  public void agregarObservador(ObservadorDispatcher observador) {
    if (observador != null) {
      this.observadores.add(observador);
    }
  }

  public void eliminarObservador(ObservadorDispatcher observador) {
    this.observadores.remove(observador);
  }

  @Override
  public synchronized void enviar(String host, int puerto, byte[] datos) {
    if (this.hilo == null) {
      throw new IllegalStateException("El dispatcher no está activo. Llama a iniciar() primero.");
    }
    encolar(crearSobre(host, puerto, datos));
  }

  public synchronized void iniciar() {
    if (this.hilo != null) {
      return;
    }
    this.cola.clear();
    this.hilo = new Thread(this::despacharSobres, "dispatcher");
    iniciarHilo(this.hilo);
  }

  public synchronized void detener() {
    Thread actual = this.hilo;
    if (actual == null) {
      return;
    }
    this.hilo = null;
    List<Sobre> pendientes = new ArrayList<>();
    this.cola.drainTo(pendientes);
    for (Sobre sobre : pendientes) {
      enviarSobre(sobre);
    }
    detenerHilo(actual);
  }

  public boolean estaActivo() {
    return this.hilo != null;
  }

  private Sobre crearSobre(String host, int puerto, byte[] datos) {
    byte[] contenido = datos == null ? new byte[0] : datos;
    return new Sobre(host, puerto, contenido);
  }

  private void encolar(Sobre sobre) {
    try {
      this.cola.put(sobre);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
    }
  }

  private void despacharSobres() {
    while (validarHiloActivo()) {
      try {
        Sobre sobre = this.cola.take();
        enviarSobre(sobre);
      } catch (InterruptedException error) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }

  private boolean validarHiloActivo() {
    return !Thread.currentThread().isInterrupted();
  }

  private void enviarSobre(Sobre sobre) {
    for (ObservadorDispatcher observador : this.observadores) {
      try {
        observador.alEnviar(sobre.host(), sobre.puerto(), sobre.datos());
      } catch (IOException error) {
        System.err.println("No se pudo enviar a " + sobre.host() + ":" + sobre.puerto()
          + ": " + error.getMessage());
      }
    }
  }

  private void detenerHilo(Thread actual) {
    actual.interrupt();
    try {
      actual.join(2000);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
    }
  }

  private void iniciarHilo(Thread hilo) {
    hilo.setDaemon(true);
    hilo.start();
  }
}

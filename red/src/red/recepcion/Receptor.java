package red.recepcion;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import red.api.IReceptorExterno;
import red.observadores.ObservadorReceptor;

public class Receptor implements ObservadorReceptor {

  private final BlockingQueue<byte[]> cola = new LinkedBlockingQueue<>();
  private final List<IReceptorExterno> receptores = new CopyOnWriteArrayList<>();
  private final ServidorTCP servidor;
  private volatile Thread hilo;

  public Receptor() {
    this.servidor = new ServidorTCP();
    this.servidor.agregarObservador(this);
  }

  public void agregarReceptor(IReceptorExterno receptor) {
    if (receptor != null) {
      this.receptores.add(receptor);
    }
  }

  public void eliminarReceptor(IReceptorExterno receptor) {
    this.receptores.remove(receptor);
  }

  @Override
  public void alRecibir(byte[] datos) {
    try {
      this.cola.put(datos == null ? new byte[0] : datos);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
    }
  }

  public synchronized void iniciarConexion(int puerto) {
    if (this.hilo != null) {
      return;
    }
    this.servidor.iniciarConexion(puerto);
    if (!this.servidor.estaActivo()) {
      return;
    }
    this.cola.clear();
    this.hilo = new Thread(() -> {
      while (!Thread.currentThread().isInterrupted()) {
        try {
          byte[] datos = this.cola.take();
          for (IReceptorExterno receptor : this.receptores) {
            try {
              receptor.alRecibir(datos);
            } catch (Exception error) {
              System.err.println("Error al procesar un mensaje: " + error.getMessage());
            }
          }
        } catch (InterruptedException error) {
          Thread.currentThread().interrupt();
          return;
        }
      }
    }, "receptor");
    this.hilo.setDaemon(true);
    this.hilo.start();
  }

  public synchronized void detenerConexion() {
    this.servidor.detenerConexion();
    Thread actual = this.hilo;
    if (actual == null) {
      return;
    }
    this.hilo = null;
    actual.interrupt();
    try {
      actual.join(2000);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
    }
  }

  public boolean estaActivo() {
    return this.hilo != null && this.servidor.estaActivo();
  }

  public int obtenerPuerto() {
    return this.servidor.obtenerPuerto();
  }
}

package red.recepcion;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import red.observadores.ObservadorReceptor;

public class ServidorTCP {

  private final List<ObservadorReceptor> observadores = new CopyOnWriteArrayList<>();
  private volatile ServerSocket servidor;
  private Thread hilo;

  public void agregarObservador(ObservadorReceptor observador) {
    if (observador != null) {
      this.observadores.add(observador);
    }
  }

  public void eliminarObservador(ObservadorReceptor observador) {
    this.observadores.remove(observador);
  }

  public synchronized void iniciarConexion(int puerto) {
    if (this.servidor != null) {
      return;
    }
    this.servidor = abrirServidor(puerto);
    this.hilo = new Thread(this::aceptarConexiones, "servidor-tcp");
    iniciarHilo(this.hilo);
  }

  public void notificarObservadores(byte[] datos) {
    for (ObservadorReceptor observador : this.observadores) {
      observador.alRecibir(datos);
    }
  }

  public synchronized void detenerConexion() {
    ServerSocket actual = this.servidor;
    this.servidor = null;
    cerrarServidor(actual);
    if (this.hilo != null) {
      this.hilo.interrupt();
      this.hilo = null;
    }
  }

  public boolean estaActivo() {
    ServerSocket actual = this.servidor;
    return actual != null && !actual.isClosed();
  }

  public int obtenerPuerto() {
    ServerSocket actual = this.servidor;
    return actual == null ? -1 : actual.getLocalPort();
  }

  private ServerSocket abrirServidor(int puerto) {
    try {
      return new ServerSocket(puerto);
    } catch (IOException error) {
      throw new IllegalStateException("No se pudo abrir el servidor TCP en el puerto " + puerto + ": " + error.getMessage(), error);
    }
  }

  private void aceptarConexiones() {
    while (validarServidorActivo(this.servidor)) {
      ServerSocket actual = this.servidor;
      try {
        aceptarConexion(actual);
      } catch (IOException error) {
        if (!validarServidorActivo(this.servidor)) {
          return;
        }
        System.err.println("Error al aceptar una conexión: " + error.getMessage());
      }
    }
  }

  private void atenderCliente(Socket cliente) {
    Thread lector = new Thread(() -> procesarCliente(cliente), "lector-tcp-" + cliente.getPort());
    iniciarHilo(lector);
  }

  private void procesarCliente(Socket cliente) {
    try (DataInputStream entrada = new DataInputStream(new BufferedInputStream(cliente.getInputStream()))) {
      int longitud = entrada.readInt();
      if (!validarLongitud(longitud)) {
        throw new IOException("Tamaño de paquete no permitido: " + longitud);
      }
      byte[] datos = new byte[longitud];
      entrada.readFully(datos);
      notificarObservadores(datos);
    } catch (Exception error) {
      registrarErrorCliente(cliente, error);
    } finally {
      cerrarCliente(cliente);
    }
  }

  private void cerrarCliente(Socket cliente) {
    try {
      cliente.close();
    } catch (IOException ignorado) {
    }
  }

  private void cerrarServidor(ServerSocket servidor) {
    if (servidor == null) {
      return;
    }
    try {
      servidor.close();
    } catch (IOException error) {
      System.err.println("No se pudo cerrar el servidor TCP: " + error.getMessage());
    }
  }

  private void iniciarHilo(Thread hilo) {
    hilo.setDaemon(true);
    hilo.start();
  }

  private void aceptarConexion(ServerSocket servidor) throws IOException {
    Socket cliente = servidor.accept();
    atenderCliente(cliente);
  }

  private boolean validarServidorActivo(ServerSocket servidor) {
    return servidor != null && !servidor.isClosed();
  }

  private boolean validarLongitud(int longitud) {
    return longitud >= 0;
  }

  private void registrarErrorCliente(Socket cliente, Exception error) {
    if (validarServidorActivo(this.servidor) && !(error instanceof EOFException)) {
      System.err.println("Error al leer del cliente " + cliente.getPort() + ": " + error.getMessage());
    }
  }
}

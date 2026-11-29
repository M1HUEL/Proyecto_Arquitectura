package red.envio;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import red.observadores.ObservadorDispatcher;

public class ClienteTCP implements ObservadorDispatcher {

  @Override
  public void alEnviar(String host, int puerto, byte[] datos) throws IOException {
    byte[] contenido = datos == null ? new byte[0] : datos;
    try (Socket socket = new Socket(host, puerto)) {
      try (DataOutputStream salida = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {
        salida.writeInt(contenido.length);
        salida.write(contenido);
        salida.flush();
      }
    }
  }
}

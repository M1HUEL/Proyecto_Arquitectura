package juego.manejador;

import comun.dto.CartaDTO;
import comun.dto.CasillaValidadaDTO;
import comun.dto.JugadorDTO;
import comun.dto.PartidaDTO;
import comun.dto.PartidaTerminadaDTO;
import comun.dto.PatronDuplicadoDTO;
import comun.dto.PatronValidadoDTO;
import comun.dto.VictoriaValidadaDTO;
import comun.evento.Evento;
import comun.tema.Tema;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.swing.SwingUtilities;
import juego.modelo.Carta;
import juego.modelo.Jugador;
import juego.modelo.ModeloJuego;
import juego.modelo.TipoMensaje;
import red.api.IReceptorExterno;
import serializador.ISerializador;

public class ManejadorSocket implements IManejador, IReceptorExterno {

  private final ModeloJuego modelo;
  private final ISerializador serializador;
  private final Runnable alIniciar;
  private final BlockingQueue<Evento> entrantes = new LinkedBlockingQueue<>();

  public ManejadorSocket(ModeloJuego modelo, ISerializador serializador, Runnable alIniciar) {
    if (modelo == null) {
      throw new IllegalArgumentException("El modelo no puede ser nulo");
    }
    if (serializador == null) {
      throw new IllegalArgumentException("El serializador no puede ser nulo");
    }
    if (alIniciar == null) {
      throw new IllegalArgumentException("El manejador de inicio no puede ser nulo");
    }
    this.modelo = modelo;
    this.serializador = serializador;
    this.alIniciar = alIniciar;
  }

  @Override
  public void alRecibir(byte[] datos) {
    this.entrantes.add(this.serializador.deserializar(datos, Evento.class));
    this.recibirMensaje();
  }

  @Override
  public void recibirMensaje() {
    Evento evento = this.entrantes.poll();
    if (evento == null) {
      return;
    }
    SwingUtilities.invokeLater(() -> this.procesar(evento));
  }

  private void procesar(Evento evento) {
    if (evento.tema() == Tema.DOMINIO_INICIAR_PARTIDA && !this.modelo.tieneJugadores()) {
      PartidaDTO partida = evento.contenido(PartidaDTO.class);
      List<Jugador> jugadores = new ArrayList<>();
      for (JugadorDTO datosJugador : partida.jugadores()) {
        Carta[][] cartas = new Carta[partida.filas()][partida.columnas()];
        for (int fila = 0; fila < partida.filas(); fila++) {
          for (int columna = 0; columna < partida.columnas(); columna++) {
            CartaDTO datosCarta = partida.cartas().get(fila * partida.columnas() + columna);
            cartas[fila][columna] = new Carta(datosCarta.nombre(), datosCarta.imagen());
          }
        }
        jugadores.add(new Jugador(datosJugador.nombre(), 0, "", cartas));
      }
      this.modelo.establecerJugadores(jugadores);
      this.modelo.establecerCartasRestantes(partida.cartas().size());
      this.alIniciar.run();
      return;
    }

    if (evento.tema() == Tema.DOMINIO_CANTAR_CARTA && this.modelo.tieneJugadores()) {
      CartaDTO datos = evento.contenido(CartaDTO.class);
      this.modelo.gritarCarta(new Carta(datos.nombre(), datos.imagen()), datos.cartasRestantes());
      return;
    }

    if (evento.tema() == Tema.DOMINIO_CASILLA_VALIDADA && this.modelo.tieneJugadores()) {
      CasillaValidadaDTO datos = evento.contenido(CasillaValidadaDTO.class);
      this.modelo.establecerPuntaje(datos.idJugador(), datos.puntos());
      this.limpiarMensaje();
      return;
    }

    if (evento.tema() == Tema.DOMINIO_CASILLA_INVALIDADA && this.modelo.tieneJugadores()) {
      CasillaValidadaDTO datos = evento.contenido(CasillaValidadaDTO.class);
      this.mostrarMensaje(datos.idJugador(), TipoMensaje.CASILLA_INVALIDA);
      return;
    }

    if (evento.tema() == Tema.DOMINIO_PATRON_VALIDADO && this.modelo.tieneJugadores()) {
      PatronValidadoDTO datos = evento.contenido(PatronValidadoDTO.class);
      this.modelo.establecerPuntaje(datos.idJugador(), datos.puntos());
      this.mostrarMensaje(datos.idJugador(), TipoMensaje.PATRON_VALIDO);
      return;
    }

    if (evento.tema() == Tema.DOMINIO_PATRON_INVALIDADO && this.modelo.tieneJugadores()) {
      PatronValidadoDTO datos = evento.contenido(PatronValidadoDTO.class);
      this.mostrarMensaje(datos.idJugador(), TipoMensaje.PATRON_INVALIDO);
      return;
    }

    if (evento.tema() == Tema.DOMINIO_PATRON_DUPLICADO && this.modelo.tieneJugadores()) {
      PatronDuplicadoDTO datos = evento.contenido(PatronDuplicadoDTO.class);
      this.mostrarMensaje(datos.idJugador(), TipoMensaje.PATRON_DUPLICADO);
      return;
    }

    if (evento.tema() == Tema.DOMINIO_VICTORIA_INVALIDADA && this.modelo.tieneJugadores()) {
      VictoriaValidadaDTO datos = evento.contenido(VictoriaValidadaDTO.class);
      TipoMensaje tipo = switch (datos.motivo()) {
        case "sin_carta_llena" -> TipoMensaje.SIN_CARTA_LLENA;
        case "tablero_incompleto" -> TipoMensaje.TABLERO_INCOMPLETO;
        default -> TipoMensaje.VICTORIA_INVALIDA;
      };
      this.mostrarMensaje(datos.idJugador(), tipo);
      return;
    }

    if (evento.tema() == Tema.DOMINIO_PARTIDA_TERMINADA) {
      PartidaTerminadaDTO datos = evento.contenido(PartidaTerminadaDTO.class);
      if (datos.termino()) {
        this.modelo.establecerGanador(datos.idJugadorGanador());
        this.mostrarMensaje(datos.idJugadorGanador(),
          "cartas".equals(datos.motivo()) ? TipoMensaje.FIN_CARTAS : TipoMensaje.VICTORIA);
      } else {
        this.modelo.establecerGanador(null);
        this.limpiarMensaje();
      }
    }
  }

  private void limpiarMensaje() {
    this.modelo.establecerMensaje(null, TipoMensaje.NINGUNO);
    this.modelo.notificarObservadores();
  }

  private void mostrarMensaje(String idJugador, TipoMensaje tipo) {
    this.limpiarMensaje();
    this.modelo.establecerMensaje(idJugador, tipo);
    this.modelo.notificarObservadores();
  }
}

package juego.jugarloteria.manejador;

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
import javax.swing.SwingUtilities;
import juego.manejador.IManejador;
import juego.jugarloteria.modelo.Carta;
import juego.jugarloteria.modelo.Jugador;
import juego.jugarloteria.modelo.ModeloJuego;
import juego.jugarloteria.modelo.Patron;
import juego.jugarloteria.modelo.TipoMensaje;
import red.api.IReceptorExterno;
import serializador.ISerializador;

public class ManejadorSocket implements IManejador, IReceptorExterno {

  private final ModeloJuego modelo;
  private final ISerializador serializador;
  private final Runnable alIniciar;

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
    this.recibirMensaje(this.serializador.deserializar(datos, Evento.class));
  }

  @Override
  public void recibirMensaje(Evento evento) {
    SwingUtilities.invokeLater(() -> {
      if (evento.tema() == Tema.DOMINIO_INICIAR_PARTIDA
        && this.modelo.obtenerJugadores().isEmpty()) {
        PartidaDTO partida = evento.contenido(PartidaDTO.class);
        List<Jugador> jugadores = new ArrayList<>();
        for (int indice = 0; indice < partida.jugadores().size(); indice++) {
          JugadorDTO datosJugador = partida.jugadores().get(indice);
          List<CartaDTO> cartasTablero = partida.tableros().get(indice);
          Carta[][] cartas = new Carta[partida.filas()][partida.columnas()];
          for (int fila = 0; fila < partida.filas(); fila++) {
            for (int columna = 0; columna < partida.columnas(); columna++) {
              CartaDTO datosCarta = cartasTablero.get(fila * partida.columnas() + columna);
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

      if (evento.tema() == Tema.DOMINIO_CANTAR_CARTA
        && !this.modelo.obtenerJugadores().isEmpty()) {
        CartaDTO datos = evento.contenido(CartaDTO.class);
        this.modelo.establecerCartaActual(new Carta(datos.nombre(), datos.imagen()));
        this.modelo.establecerCartasRestantes(datos.cartasRestantes());
        this.modelo.establecerMensaje(null, TipoMensaje.NINGUNO);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_CASILLA_VALIDADA
        && !this.modelo.obtenerJugadores().isEmpty()) {
        CasillaValidadaDTO datos = evento.contenido(CasillaValidadaDTO.class);
        this.modelo.establecerCasillaMarcada(datos.idJugador(), datos.fila(), datos.columna());
        this.modelo.establecerPuntaje(datos.idJugador(), datos.puntos());
        this.modelo.establecerMensaje(null, TipoMensaje.NINGUNO);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_CASILLA_INVALIDADA
        && !this.modelo.obtenerJugadores().isEmpty()) {
        CasillaValidadaDTO datos = evento.contenido(CasillaValidadaDTO.class);
        this.modelo.establecerMensaje(datos.idJugador(), TipoMensaje.CASILLA_INVALIDA);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_PATRON_VALIDADO
        && !this.modelo.obtenerJugadores().isEmpty()) {
        PatronValidadoDTO datos = evento.contenido(PatronValidadoDTO.class);
        this.modelo.agregarPatron(datos.idJugador(), Patron.desdeNombre(datos.nombrePatron()));
        this.modelo.establecerPuntaje(datos.idJugador(), datos.puntos());
        this.modelo.establecerMensaje(datos.idJugador(), TipoMensaje.PATRON_VALIDO);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_PATRON_INVALIDADO
        && !this.modelo.obtenerJugadores().isEmpty()) {
        PatronValidadoDTO datos = evento.contenido(PatronValidadoDTO.class);
        this.modelo.establecerMensaje(datos.idJugador(), TipoMensaje.PATRON_INVALIDO);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_PATRON_DUPLICADO
        && !this.modelo.obtenerJugadores().isEmpty()) {
        PatronDuplicadoDTO datos = evento.contenido(PatronDuplicadoDTO.class);
        this.modelo.establecerMensaje(datos.idJugador(), TipoMensaje.PATRON_DUPLICADO);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_VICTORIA_INVALIDADA
        && !this.modelo.obtenerJugadores().isEmpty()) {
        VictoriaValidadaDTO datos = evento.contenido(VictoriaValidadaDTO.class);
        TipoMensaje mensaje = switch (datos.motivo()) {
          case "sin_carta_llena" -> TipoMensaje.SIN_CARTA_LLENA;
          case "tablero_incompleto" -> TipoMensaje.TABLERO_INCOMPLETO;
          default -> TipoMensaje.VICTORIA_INVALIDA;
        };
        this.modelo.establecerMensaje(datos.idJugador(), mensaje);
        return;
      }

      if (evento.tema() == Tema.DOMINIO_VICTORIA_VALIDADA) {
        return;
      }

      if (evento.tema() == Tema.DOMINIO_PARTIDA_TERMINADA) {
        PartidaTerminadaDTO datos = evento.contenido(PartidaTerminadaDTO.class);
        String idGanador = datos.termino() ? datos.idJugadorGanador() : null;
        TipoMensaje mensaje;
        if (!datos.termino()) {
          mensaje = TipoMensaje.NINGUNO;
        } else {
          mensaje = "cartas".equals(datos.motivo()) ? TipoMensaje.FIN_CARTAS : TipoMensaje.VICTORIA;
        }
        this.modelo.establecerGanador(idGanador);
        this.modelo.establecerMensaje(idGanador, mensaje);
      }
    });
  }
}

package juego.iniciarpartida.manejador;

import comun.dto.CartaDTO;
import comun.dto.EstadoJugadorDTO;
import comun.dto.JugadorDTO;
import comun.dto.JugadorSalioDTO;
import comun.dto.PartidaCanceladaDTO;
import comun.dto.TableroAsignadoDTO;
import comun.dto.TableroInvalidoDTO;
import comun.dto.TablerosDisponiblesDTO;
import comun.evento.Evento;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import juego.iniciarpartida.modelo.EstadoJugadorInicio;
import juego.iniciarpartida.modelo.EstadoPartidaInicio;
import juego.iniciarpartida.modelo.ModeloInicio;
import juego.iniciarpartida.modelo.TipoMensajeInicio;
import juego.manejador.IManejador;
import juego.iniciarpartida.modelo.Carta;
import juego.iniciarpartida.modelo.Jugador;
import red.api.IReceptorExterno;
import serializador.ISerializador;

public class ManejadorInicio implements IManejador, IReceptorExterno {

  private final ModeloInicio modelo;
  private final ISerializador serializador;

  public ManejadorInicio(ModeloInicio modelo, ISerializador serializador) {
    if (modelo == null) {
      throw new IllegalArgumentException("El modelo no puede ser nulo");
    }
    if (serializador == null) {
      throw new IllegalArgumentException("El serializador no puede ser nulo");
    }
    this.modelo = modelo;
    this.serializador = serializador;
  }

  @Override
  public void alRecibir(byte[] datos) {
    this.recibirMensaje(this.serializador.deserializar(datos, Evento.class));
  }

  @Override
  public void recibirMensaje(Evento evento) {
    SwingUtilities.invokeLater(() -> {
      switch (evento.tema()) {
        case DOMINIO_TABLEROS_DISPONIBLES -> {
          TablerosDisponiblesDTO datos = evento.contenido(TablerosDisponiblesDTO.class);
          this.modelo.establecerTableros(this.aTableros(datos.tableros(), datos.columnas()));
          this.modelo.establecerJugadores(this.aJugadores(datos.jugadores()));
          this.modelo.establecerMensaje(null, TipoMensajeInicio.NINGUNO);
        }
        case DOMINIO_TABLERO_ASIGNADO -> {
          TableroAsignadoDTO datos = evento.contenido(TableroAsignadoDTO.class);
          this.modelo.establecerTableroAsignado(datos.idJugador(), datos.indiceTablero());
        }
        case DOMINIO_TABLERO_INVALIDO -> {
          TableroInvalidoDTO datos = evento.contenido(TableroInvalidoDTO.class);
          this.modelo.establecerMensaje(datos.idJugador(), TipoMensajeInicio.TABLERO_INVALIDO);
        }
        case DOMINIO_ESTADO_JUGADOR -> {
          EstadoJugadorDTO datos = evento.contenido(EstadoJugadorDTO.class);
          this.modelo.establecerEstado(datos.idJugador(), datos.listo()
            ? EstadoJugadorInicio.LISTO
            : EstadoJugadorInicio.ELIGIENDO);
        }
        case DOMINIO_JUGADOR_SALIO -> {
          JugadorSalioDTO datos = evento.contenido(JugadorSalioDTO.class);
          this.modelo.establecerMensaje(datos.idJugador(), TipoMensajeInicio.JUGADOR_SALIO);
        }
        case DOMINIO_PARTIDA_CANCELADA -> {
          PartidaCanceladaDTO datos = evento.contenido(PartidaCanceladaDTO.class);
          this.modelo.establecerMensaje(datos.idJugador(), TipoMensajeInicio.PARTIDA_CANCELADA);
          this.modelo.establecerEstadoPartida(EstadoPartidaInicio.CANCELADA);
        }
        case DOMINIO_PARTIDA_LISTA -> {
          this.modelo.establecerEstadoPartida(EstadoPartidaInicio.INICIADA);
          this.modelo.establecerMensaje(null, TipoMensajeInicio.PARTIDA_INICIADA);
        }
        default -> {
        }
      }
    });
  }

  private List<Carta[][]> aTableros(List<List<CartaDTO>> tableros, int columnas) {
    List<Carta[][]> resultado = new ArrayList<>();
    for (List<CartaDTO> tablero : tableros) {
      int filas = tablero.size() / columnas;
      Carta[][] cartas = new Carta[filas][columnas];
      for (int indice = 0; indice < tablero.size(); indice++) {
        CartaDTO datos = tablero.get(indice);
        cartas[indice / columnas][indice % columnas] =
          new Carta(datos.nombre(), datos.imagen());
      }
      resultado.add(cartas);
    }
    return resultado;
  }

  private List<Jugador> aJugadores(List<JugadorDTO> jugadores) {
    List<Jugador> resultado = new ArrayList<>();
    for (JugadorDTO datos : jugadores) {
      resultado.add(new Jugador(datos.nombre()));
    }
    return resultado;
  }
}

# DESCRIPCION_DIAGRAMA_PAQUETES

Descripción de los paquetes que aparecen en `paquetes.mmd` y `paquetes.puml`. Los diagramas muestran únicamente los paquetes y sus dependencias; en este archivo se detalla qué contiene cada uno.

| Paquete | Jar | Contiene | Rol |
|---|---|---|---|
| `ensamblador` | `ensamblador.jar` | `Configuracion`, `Main` | Composition root: elige modo, hosts, puertos y jugadores. |
| `broker` | `broker.jar` | `Broker`, `GestorSuscriptores`, `Suscriptor`, `Main` | Middleware pub/sub: enruta `Evento` por `Tema` y administra destinos. |
| `comun` | `comun.jar` | `Main` | Punto de entrada de demostración del módulo. |
| `comun.dto` | `comun.jar` | `CartaDTO`, `CasillaValidadaDTO`, `JugadorDTO`, `PartidaDTO`, `PartidaTerminadaDTO`, `PatronDuplicadoDTO`, `PatronValidadoDTO`, `ValidarCasillaDTO`, `ValidarPatronDTO`, `ValidarVictoriaDTO`, `VictoriaValidadaDTO` | Contratos de datos serializables compartidos entre nodos. |
| `comun.evento` | `comun.jar` | `Evento` | Sobre serializable con `tema`, `contenido` e `idSolicitud`. |
| `comun.tema` | `comun.jar` | `Tema` | Claves de enrutamiento pub/sub. |
| `serializador` | `serializador.jar` | `ISerializador`, `Serializador`, `Main` | Convierte objetos en bytes y viceversa. |
| `red.api` | `red-api.jar` | `IDispatcher`, `IReceptorExterno`, `Main` | Puertos de salida y entrada de red. |
| `red` | `red.jar` | `Main` | Punto de entrada de demostración del módulo. |
| `red.recepcion` | `red.jar` | `Receptor`, `ServidorTCP` | Entrada TCP: acepta conexiones, lee mensajes y notifica observadores. |
| `red.envio` | `red.jar` | `Dispatcher`, `ClienteTCP`, `DispatcherFactory` | Salida TCP: encola sobres y los envía por socket. |
| `red.observadores` | `red.jar` | `ObservadorReceptor`, `ObservadorDispatcher` | Contratos de seguimiento de recepción y envío. |
| `dominio` | `dominio.jar` | `Main` | Punto de entrada de demostración del módulo. |
| `dominio.fachada` | `dominio.jar` | `IFachada`, `Fachada` | Puerto de entrada del dominio; deserializa, despacha por `Tema` y publica resultados. |
| `dominio.griton` | `dominio.jar` | `IGriton`, `Griton` | Canta cartas y publica el agotamiento del mazo. |
| `dominio.negocios` | `dominio.jar` | `IFachadaNegocios`, `FachadaNegocios` | Contrato y fachada de reglas; delega las validaciones a `Partida`. |
| `dominio.negocios.modelo` | `dominio.jar` | `Baraja`, `Carta`, `Casilla`, `Jugador`, `Mazo`, `Partida`, `Patron`, `Tablero` | Núcleo de reglas: marcado, patrones, puntaje, duplicados y ganador. |
| `juego` | `juego.jar` | `Main` | Punto de entrada de demostración del cliente. |
| `juego.controlador` | `juego.jar` | `ControladorJuego` | Convierte acciones de la vista en operaciones del modelo. |
| `juego.fachada` | `juego.jar` | `IFachada`, `FachadaJuego` | Contrato de validaciones del cliente; envía solicitudes con `idSolicitud` y completa la espera. |
| `juego.manejador` | `juego.jar` | `IManejador`, `ManejadorSocket` | Contrato de recepción y traducción de eventos entrantes al modelo. |
| `juego.modelo` | `juego.jar` | `IModelo`, `ModeloJuego`, `Carta`, `Jugador`, `Patron`, `TipoMensaje` | Estado local del jugador, contrato de modelo y tipos de mensaje de la vista. |
| `juego.observador` | `juego.jar` | `IObservador` | Contrato de observadores del modelo. |
| `juego.vista` | `juego.jar` | `VistaJuego`, `PanelJugador`, `PanelAcciones`, `DialogoGanador` | Presentación Swing: ventana, paneles y diálogo de ganador. |

Las dependencias entre paquetes están representadas con flechas punteadas en `paquetes.mmd` y `paquetes.puml`.

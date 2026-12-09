# DESCRIPCION_DIAGRAMA_DESPLIEGUE

Descripción de los nodos y relaciones que aparecen en `despliegue.mmd`, `despliegue.puml` y `despliegue-deployment.mmd`. Los diagramas muestran únicamente nodos y relaciones; aquí se detalla qué hace cada nodo, qué contiene y qué necesita para instalarse.

En modo `local`, los cuatro nodos se ejecutan en el mismo host/JVM; se mantienen separados porque escuchan puertos distintos.

## Nodos

| Nodo | Descripción | Componentes principales | Dirección por defecto | Requerimientos de instalación |
|---|---|---|---|---|
| Broker | Middleware pub/sub. Recibe `Evento`, lo serializa y lo entrega a los suscriptores según `Tema`. | `ensamblador.Main` (modo broker), `Broker`, `GestorSuscriptores`, `Suscriptor`, `red.recepcion.Receptor`, `red.recepcion.ServidorTCP`, `red.envio.Dispatcher`, `red.envio.ClienteTCP`, `serializador.Serializador`. | `localhost:9000` | Java 26; jars `ensamblador`, `broker`, `comun`, `red`, `red-api`, `serializador`; puerto 9000 libre; acceso TCP desde dominio y juegos. |
| Dominio | Núcleo de reglas. Procesa validaciones, publica respuestas, inicio de partida, cantos, duplicados y fin de partida. | `ensamblador.Main` (modo dominio), `dominio.fachada.Fachada`, `FachadaNegocios`, `Partida`, `Jugador`, `Tablero`, `Griton`, `red.recepcion.Receptor`, `red.envio.Dispatcher`, `serializador.Serializador`. | `localhost:9001` | Java 26; jars `ensamblador`, `dominio`, `comun`, `red`, `red-api`, `serializador`; puerto 9001 libre; acceso TCP al broker:9000; lista de nombres de jugadores. |
| Juego 1 | Cliente Swing del Jugador 1. Envía validaciones y muestra mensajes, tablero y ganador. | `ensamblador.Main` (modo juego), `FachadaJuego`, `ModeloJuego`, `ManejadorSocket`, `VistaJuego`, `ControladorJuego`, `red.recepcion.Receptor`, `red.envio.Dispatcher`, `serializador.Serializador`. | `localhost:9002` | Java 26 con entorno gráfico para Swing; jars `ensamblador`, `juego`, `comun`, `red`, `red-api`, `serializador`; puerto 9002 libre; acceso TCP al broker:9000. |
| Juego 2 | Cliente Swing del Jugador 2. Mismo papel que Juego 1, con otro jugador y otro puerto. | `ensamblador.Main` (modo juego), `FachadaJuego`, `ModeloJuego`, `ManejadorSocket`, `VistaJuego`, `ControladorJuego`, `red.recepcion.Receptor`, `red.envio.Dispatcher`, `serializador.Serializador`. | `localhost:9004` | Java 26 con entorno gráfico para Swing; jars `ensamblador`, `juego`, `comun`, `red`, `red-api`, `serializador`; puerto 9004 libre; acceso TCP al broker:9000. |

## Comunicaciones

| Origen | Destino | Protocolo | Contenido |
|---|---|---|---|
| Juego 1 | Broker | TCP al puerto 9000 | `JUEGO_VALIDAR_CASILLA`, `JUEGO_VALIDAR_PATRON`, `JUEGO_VALIDAR_VICTORIA`, con `idSolicitud`. |
| Juego 2 | Broker | TCP al puerto 9000 | Los mismos temas de validación, con `idSolicitud`. |
| Broker | Dominio | TCP al puerto 9001 | Validaciones `JUEGO_VALIDAR_*` reenviadas. |
| Dominio | Broker | TCP | `DOMINIO_INICIAR_PARTIDA`, `DOMINIO_CANTAR_CARTA`, respuestas válidas/inválidas y `DOMINIO_PATRON_DUPLICADO`. |
| Dominio | Broker | TCP | `DOMINIO_PARTIDA_TERMINADA` con motivo `victoria` o `cartas`. |
| Dominio | Broker | TCP | `DOMINIO_FIN_CARTAS` para que el broker lo devuelva al dominio. |
| Broker | Dominio | TCP al puerto 9001 | `DOMINIO_FIN_CARTAS` reenviado. |
| Broker | Juego 1 | TCP al puerto 9002 | Temas de partida: inicio, carta, casillas, patrones, victoria, duplicado y fin. |
| Broker | Juego 2 | TCP al puerto 9004 | Los mismos temas de partida. |

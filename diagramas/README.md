# Diagramas de la arquitectura

Estilo asignado: **pub/sub con broker sobre TCP**, organizado por capas.

- **Dominio**: núcleo de reglas. No conoce la UI; publica resultados mediante `IDispatcher`.
- **Aplicación/presentación**: `juego`, cliente Swing que envía validaciones y consume eventos de partida.
- **Infraestructura**: `broker`, `red`, `serializador`. Implementa el transporte y el enrutamiento.
- **Contratos**: `comun` y `red-api`. Definen `Evento`, `Tema`, DTOs y puertos de entrada/salida.
- **Composición**: `ensamblador` arma cada modo (`local`, `broker`, `dominio`, `juego`).

## Identificación de diagramas

| Archivo | Herramienta | Tipo | Contenido |
|---|---|---|---|
| `despliegue.mmd` | **Mermaid** | `flowchart` compatible | Descripción de nodos, comunicaciones y requerimientos de instalación. |
| `despliegue-deployment.mmd` | **Mermaid** | `deployment` | Versión completa; requiere renderer con soporte para `deployment`. |
| `despliegue.puml` | **PlantUML** | Diagrama de despliegue UML/StarUML | `Device`, `Execution Environment`, `Artifact`, `Component`, `<<deploy>>` y communication paths `<<TCP>>`, con descripción y requerimientos en notas. |
| `despliegue-vista-general.puml` | **PlantUML** | Vista general compacta | Solo los cuatro nodos, comunicaciones y requerimientos breves; pensada para el editor web de PlantUML. |
| `despliegue-relaciones.puml` | **PlantUML** | Relaciones entre nodos | Solo los cuatro nodos principales y sus communication paths `<<TCP>>`, sin componentes internos. |
| `despliegue-broker.puml` | **PlantUML** | Nodo broker | Detalle del broker con sus componentes, artefactos e interfaces; toma como referencia `despliegue.puml`. |
| `despliegue-dominio.puml` | **PlantUML** | Nodo dominio | Detalle del dominio con sus componentes, artefactos e interfaces; toma como referencia `despliegue.puml`. |
| `despliegue-juego1.puml` | **PlantUML** | Nodo juego 1 | Detalle del cliente 1 con sus componentes, artefactos e interfaces; toma como referencia `despliegue.puml`. |
| `despliegue-juego2.puml` | **PlantUML** | Nodo juego 2 | Detalle del cliente 2 con sus componentes, artefactos e interfaces; toma como referencia `despliegue.puml`. |
| `componentes.puml` | **PlantUML** | Diagrama de componentes maestro | Jars como componentes `<<JAR>>` con nota de rol y paquetes; un componente por clase; relaciones `..|>` / `..>`. |
| `componentes-ensamblador.puml` | **PlantUML** | Componentes de `ensamblador.jar` | `Configuracion` y el wiring real desde el punto de entrada. |
| `componentes-broker.puml` | **PlantUML** | Componentes de `broker.jar` | `Broker`, `GestorSuscriptores` y `Suscriptor`, con sus puertos. |
| `componentes-dominio.puml` | **PlantUML** | Componentes de `dominio.jar` | Fachadas, gritón y modelo de reglas. |
| `componentes-juego.puml` | **PlantUML** | Componentes de `juego.jar` | Fachada, manejador, modelo, controlador y vista Swing. |
| `componentes-red-api.puml` | **PlantUML** | Componentes de `red-api.jar` | Puertos `IDispatcher` e `IReceptorExterno` y quién los usa o realiza. |
| `componentes-red.puml` | **PlantUML** | Componentes de `red.jar` | Recepción, envío y observadores TCP. |
| `componentes-serializador.puml` | **PlantUML** | Componentes de `serializador.jar` | `ISerializador` y `Serializador`. |
| `componentes-comun.puml` | **PlantUML** | Componentes de `comun.jar` | `Evento`, `Tema` y los DTOs. |
| `componentes.mmd` | **Mermaid** | `flowchart` previo | Versión Mermaid anterior; las vistas nuevas de componentes son solo PlantUML. |
| `paquetes.mmd` | **Mermaid** | `flowchart` compatible | Solo paquetes y sus dependencias. |
| `paquetes.puml` | **PlantUML** | Diagrama de paquetes | Solo paquetes y sus dependencias. |
| `DESCRIPCION_DIAGRAMA_PAQUETES.md` | **README** | Descripción | Qué contiene cada paquete. |
| `DESCRIPCION_DIAGRAMA_DESPLIEGUE.md` | **README** | Complemento | Misma información en formato tabla. |

> Los archivos `.mmd` son para Mermaid. Los archivos `.puml` son para PlantUML.

## Diagrama de despliegue

Los diagramas `despliegue.mmd`, `despliegue.puml` y `despliegue-deployment.mmd` incluyen la descripción de cada nodo, las comunicaciones entre ellos y los requerimientos de instalación en cada nodo. El archivo [`DESCRIPCION_DIAGRAMA_DESPLIEGUE.md`](DESCRIPCION_DIAGRAMA_DESPLIEGUE.md) es un complemento con la misma información en formato tabla.

Para el editor web de PlantUML, usar `despliegue-vista-general.puml`: el diagrama detallado es muy alto y el nodo de dominio queda al final; la vista general muestra los cuatro nodos en 1007×587 px, con el dominio visible arriba.

`despliegue.puml` sigue siendo el diagrama maestro de referencia. Los archivos `despliegue-broker.puml`, `despliegue-dominio.puml`, `despliegue-juego1.puml` y `despliegue-juego2.puml` son vistas por nodo derivadas de ese maestro: incluyen el nodo completo, sus relaciones internas y los otros nodos solo como referencia para las comunicaciones. Cada uno se renderiza de forma independiente.

`despliegue-relaciones.puml` es el complemento inverso: muestra únicamente los cuatro nodos principales y todas las relaciones `<<TCP>>` entre ellos, sin componentes ni artefactos internos. Renderiza en 1571×543 px, por lo que el dominio y los juegos se ven completos en el editor web.

La versión de referencia para StarUML es `despliegue.puml`: usa los mismos elementos que armarías allí. `Device` = host, `Execution Environment` = JVM/proceso con puerto, `Artifact` = jar, `Component` = una clase por elemento, `<<deploy>>` = jar desplegado en la JVM y `<<TCP>>` = communication path entre JVMs. Los nombres son simples y el puerto se escribe entre paréntesis, por ejemplo `JVM dominio (puerto 9001)`, para que sean válidos en StarUML. `Main` no aparece como componente: es el punto de entrada y se documenta en una nota sobre `ensamblador.jar`. Las relaciones `..|>` indican que un componente realiza una interfaz y `..>` que depende de otro componente o interfaz, según los imports del código. Las versiones Mermaid son la representación equivalente para el renderer que soporta tu entorno.

## Diagrama de componentes

| Componente | Jar | Paquetes | Rol en el estilo asignado |
|---|---|---|---|
| `ensamblador.Main` | `ensamblador.jar` | `ensamblador` | Composition root: decide el modo y conecta broker, dominio, juego y red. |
| `ensamblador.Configuracion` | `ensamblador.jar` | `ensamblador` | Parametriza modo, hosts, puertos y nombres de jugadores. |
| `broker.Broker` | `broker.jar` | `broker` | Infraestructura pub/sub: recibe eventos y los entrega por `Tema`. |
| `broker.GestorSuscriptores` | `broker.jar` | `broker` | Administra el registro y la búsqueda de suscriptores. |
| `broker.Suscriptor` | `broker.jar` | `broker` | Representa un destino: id, tema, host y puerto. |
| `dominio.fachada.IFachada` | `dominio.jar` | `dominio.fachada` | Puerto de entrada del dominio hacia el broker. |
| `dominio.fachada.Fachada` | `dominio.jar` | `dominio.fachada` | Deserializa, despacha por `Tema` y publica eventos de dominio. |
| `dominio.negocios.IFachadaNegocios` | `dominio.jar` | `dominio.negocios` | Contrato del núcleo de reglas. |
| `dominio.negocios.FachadaNegocios` | `dominio.jar` | `dominio.negocios` | Delega las reglas a `Partida`. |
| `dominio.griton.IGriton` | `dominio.jar` | `dominio.griton` | Contrato del cantor de cartas. |
| `dominio.griton.Griton` | `dominio.jar` | `dominio.griton` | Canta cartas y publica el agotamiento del mazo. |
| `Partida`, `Jugador`, `Tablero`, `Patron`, `Mazo`, `Baraja`, `Carta`, `Casilla` | `dominio.jar` | `dominio.negocios.modelo` | Núcleo de reglas: marcado, patrones, puntaje, duplicados y ganador. |
| `juego.fachada.IFachada` | `juego.jar` | `juego.fachada` | Contrato de validaciones del cliente. |
| `juego.fachada.FachadaJuego` | `juego.jar` | `juego.fachada` | Envía solicitudes con `idSolicitud` y completa la espera con la respuesta del dominio. |
| `juego.modelo.ModeloJuego` | `juego.jar` | `juego.modelo` | Estado local del jugador y notificación a observadores. |
| `Carta`, `Jugador`, `Patron`, `TipoMensaje` | `juego.jar` | `juego.modelo` | Modelo usado por la vista. |
| `IModelo`, `IObservador` | `juego.jar` | `juego.modelo`, `juego.observador` | Contratos entre modelo y vista. |
| `juego.manejador.IManejador` | `juego.jar` | `juego.manejador` | Contrato de recepción en el cliente. |
| `juego.manejador.ManejadorSocket` | `juego.jar` | `juego.manejador` | Traduce eventos entrantes en cambios del modelo. |
| `VistaJuego`, `PanelJugador`, `PanelAcciones`, `DialogoGanador` | `juego.jar` | `juego.vista` | Capa de presentación Swing. |
| `juego.controlador.ControladorJuego` | `juego.jar` | `juego.controlador` | Convierte acciones del usuario en operaciones del modelo. |
| `red.api.IDispatcher` | `red-api.jar` | `red.api` | Puerto de salida hacia la red. |
| `red.api.IReceptorExterno` | `red-api.jar` | `red.api` | Puerto de entrada desde la red. |
| `red.recepcion.Receptor` | `red.jar` | `red.recepcion` | Adaptador de entrada: entrega bytes a los `IReceptorExterno`. |
| `red.recepcion.ServidorTCP` | `red.jar` | `red.recepcion` | Acepta conexiones y lee mensajes TCP. |
| `red.envio.Dispatcher` | `red.jar` | `red.envio` | Adaptador de salida: encola y envía sobres. |
| `red.envio.ClienteTCP` | `red.jar` | `red.envio` | Escribe los bytes en el socket TCP. |
| `red.envio.DispatcherFactory` | `red.jar` | `red.envio` | Crea el `Dispatcher` concreto. |
| `red.observadores.ObservadorReceptor`, `red.observadores.ObservadorDispatcher` | `red.jar` | `red.observadores` | Seguimiento de recepción y envío. |
| `serializador.ISerializador` | `serializador.jar` | `serializador` | Contrato de serialización. |
| `serializador.Serializador` | `serializador.jar` | `serializador` | Convierte objetos en bytes y viceversa. |
| `comun.evento.Evento` | `comun.jar` | `comun.evento` | Sobre serializable con `tema`, `contenido` e `idSolicitud`. |
| `comun.tema.Tema` | `comun.jar` | `comun.tema` | Claves de enrutamiento pub/sub. |
| DTOs de `comun.dto` | `comun.jar` | `comun.dto` | Contratos de datos compartidos entre nodos. |

`componentes.puml` es el diagrama maestro: cada jar se modela como un componente `<<JAR>>` que contiene directamente un componente por clase Java (StarUML no permite paquetes anidados dentro de un componente). Cada componente `<<JAR>>` lleva una nota con **Rol en el estilo asignado** y **Paquetes incluidos**. Las relaciones separan `..|>` (realiza interfaz) de `..>` (dependencia) y salen de los `imports`, los `implements` y la creación de objetos del código. Los artefactos corresponden al diagrama de despliegue, no a este. `Main` no es componente: se documenta en una nota de punto de entrada sobre `ensamblador.jar` y desde ella salen las flechas `crea` del wiring real.

Los archivos `componentes-ensamblador.puml`, `componentes-broker.puml`, `componentes-dominio.puml`, `componentes-juego.puml`, `componentes-red-api.puml`, `componentes-red.puml`, `componentes-serializador.puml` y `componentes-comun.puml` son vistas derivadas del maestro, una por jar. Cada una incluye sus componentes internos y las dependencias externas solo como referencia, para que se lea de forma independiente en el editor web de PlantUML. `componentes.mmd` se conserva como versión Mermaid previa y no se actualizó.

## Diagrama de paquetes

Los diagramas `paquetes.mmd` y `paquetes.puml` muestran solo los paquetes y sus dependencias. La descripción de qué contiene cada paquete está en [`DESCRIPCION_DIAGRAMA_PAQUETES.md`](DESCRIPCION_DIAGRAMA_PAQUETES.md).

Las flechas punteadas son dependencias de uso entre paquetes. No se dibujó dependencia hacia la JDK (`java.*`, `javax.swing.*`) para mantener el foco en la arquitectura del proyecto.

# Drone Attack — Proyecto III de Programación Orientada a Objetos (TEC)

Juego multijugador en Java: 2 jugadores, cada uno en su máquina, se conectan a un servidor por
socket TCP. Cada jugador tiene una base (cuadrícula 10x10, configurable), coloca estructuras y
ataca la base del rival con drones. Hay niebla de guerra: solo se ve del rival lo atacado o escaneado.

- **Entrega:** 8 de diciembre de 2026, 8:00 a.m., en el TecDigital. Grupos de máximo 3.
- **Entregables:** programa en Java + diagrama de clases (UML).
- **Tecnología:** Java 17 (`maven.compiler.release` en el pom), Maven, NetBeans, Windows.
- **Paquete base:** `com.mycompany.dron_attack` (no renombrarlo).
- El enunciado completo lo tiene Dylan (PDF en el TecDigital); si hay dudas, preguntarle.

## Cómo trabajar con Dylan (obligatorio)
- Hablar en español.
- Explicar **por qué** se hace cada paso, no solo el qué o el comando.
- **Antes de cambiar cualquier archivo, describir el cambio y esperar su "sí" explícito.** Avanzar paso a paso.
- Después de cada paso aprobado: compilar, hacer commit con un mensaje claro y hacer `git push`.
  Dylan no quiere hacer `git pull` ni push a mano.
- Dylan está en el 2.º semestre: ya sabe Java, POO básica, hilos y sockets (los usó en Zombie Escape).
  Explicar los patrones aplicados a este proyecto, sin teoría de más.

## Requisitos clave del enunciado
- **Cliente-servidor por TCP.** El servidor maneja los turnos, los ataques y la sincronización.
- **Estructuras** (mínimo 1 de cada una, colocadas antes de la batalla; no se pueden colocar durante ella):
  - Cuartel: sin él no se pueden enviar drones.
  - Radar: sin él no se puede hacer `scan`.
  - Torre de comunicación: necesaria para drones de largo alcance.
  - Depósito de armas: aumenta el ataque; su destrucción reduce el daño.
- **Turnos alternos con energía limitada (configurable).** Se pueden enviar varios drones por turno
  si alcanza la energía. Si no alcanza para ningún dron, solo se puede escanear o pasar.
- **Drones** (todos creados con Factory Method):
  - BombDrone: 10 de energía, 1 celda.
  - ExplosiveDrone: 20, área 3x3 centrada en el objetivo.
  - SniperDrone: 15, alcance de 6 celdas en una dirección (aleatoria o indicada), 80 % de
    precisión; si falla, se desvía a una celda adyacente al azar.
  - MultiShotDrone: 25, 3 celdas aleatorias del mapa enemigo; también elimina niebla.
- **`scan x y`:** revela un área de 3x3, costo bajo, requiere radar activo.
- **Vista:** mapa propio completo + mapa enemigo con `?` en lo oculto + panel de estado con
  energía, turno actual, estructuras activas, impactos realizados y zonas descubiertas.
  Se actualiza con Observer.
- **Chat en tiempo real** por la MISMA conexión de socket. Comando `chat texto`, que se muestra
  como `[Enemigo]: texto`. Solo texto plano; funciona aunque no sea tu turno.
- **Fin:** todas las estructuras del rival destruidas, o `surrender`. El servidor anuncia al
  ganador y desconecta a ambos.
- **TODO se usa por comandos de consola**, nada con mouse ni botones. La consola es un
  `textField` (entrada) + `textArea` (salida).
- **Patrones obligatorios:** Command, Factory Method, Observer (notificaciones y estadísticas),
  Singleton (`GameConfig`, que puede leer un `.properties` o usar valores por defecto).

## Protocolo (clase `Mensaje`: `String tipo`, `String[] parametros`, `Serializable objeto`)
Cliente → Servidor:
| Tipo | Parámetros |
|---|---|
| `NOMBRE` | [0] nombre |
| `PLACE` | [0] tipo (cuartel, radar, torre, deposito), [1] x, [2] y |
| `LISTO` | — (terminó de colocar; el servidor valida 1 de cada estructura) |
| `SEND` | [0] tipoDron (bomb, explosive, sniper, multishot), [1] x, [2] y, [3] dirección opcional (solo sniper: arriba, abajo, izquierda, derecha) |
| `SCAN` | [0] x, [1] y (centro del área 3x3) |
| `PASS` | — |
| `CHAT` | [0] texto completo |
| `SURRENDER` | — |

Servidor → Cliente:
| Tipo | Contenido |
|---|---|
| `ESTADO` | `objeto` = `VistaJugador` (distinta para cada jugador) |
| `CHAT` | [0] texto |
| `INFO` | [0] texto (resultado de una acción o un error, solo para ese cliente) |
| `EVENTO` | [0] tipo (ATACADO, ESTRUCTURA_PERDIDA, ESTRUCTURA_DESTRUIDA, RADAR_DETECTA, TURNO), [1] texto |
| `RECHAZO` | [0] motivo (y el servidor cierra la conexión) |
| `FIN` | [0] ganador ("" = empate), [1] motivo |

- `help` y `status` se resuelven en el cliente; no viajan al servidor.
- El servidor **valida todo**: `parseInt` protegido, coordenadas dentro del mapa, fase, turno y energía.
- En los `char[][]` de `VistaJugador`, las estructuras destruidas viajan con su letra en minúscula
  (`c r t d`) para que la ventana dibuje la ruina de cada una; en el texto de `status` se ven como `X`.
- **Nunca** se manda el `Mapa` del rival al cliente. Solo se manda la `VistaJugador` con `char[][]`.

## Diseño de clases (por paquete)
- `config`: `GameConfig` (Singleton, `getInstance()` con `synchronized`; tamaño del mapa, energía
  inicial y por turno, costos, tiempo por turno).
- `modelo` (servidor):
  - `Partida`: árbitro. 2 jugadores, turno, fase (ESPERANDO, PREPARACION, BATALLA, TERMINADA).
    Métodos `synchronized` que siguen el orden validar → actuar → notificar.
  - `Jugador`: nombre, `Mapa` propio, `boolean[][] revelado` del enemigo, energía, impactos, listo.
    Métodos `puedeEnviar()`, `puedeEscanear()`, `tieneTorre()`, que se calculan y no se guardan.
  - `Mapa` con `Celda[][]`: `dentro`, `colocar`, `recibirImpacto`, `contarActivas`, `todoDestruido`.
  - `Celda`: `TipoEstructura` (o null), `impactada`, `destruida`.
  - `enum TipoEstructura { CUARTEL, RADAR, TORRE, DEPOSITO }`.
- `drones`:
  - `Drone` abstracto con `getCosto()` y `getCeldasAfectadas(x, y, mapa)`, más sus 4 subclases.
  - Interfaz `LargoAlcance` (`getAlcance()`, `setDireccion()`), que implementa `SniperDrone`: Partida
    exige torre con `drone instanceof LargoAlcance` (decisión de Dylan: interfaz, no un `boolean`).
  - Factory Method real: `CreadorDrone` abstracto con `crearDrone()` y un creador concreto por
    tipo, registrados en un `Map<String, CreadorDrone>`. NO usar un `switch` (eso es Simple Factory).
- `comandos` (cliente): interfaz `Comando` con `ejecutar()`, una clase por comando y
  `ParserComandos` (texto → `Comando`; si el texto está mal, escribe el error en el `textArea`).
- `red.servidor` / `red.cliente` / `red.models`: se reusa la red de **Zombie Escape**
  (repo `github.com/dylanrc16/ZombieEscape`, paquete `com.mycompany.zombieescape.red`):
  - `ChatServer`, `ThreadConexiones`, `ThreadServidor`, `HiloEnvio` (el "cartero" que escribe
    en el socket), `Cliente`, `ThreadCliente` y `Mensaje`.
  - Cambios respecto a Zombie Escape: máximo 2 jugadores; turnos en vez de tiempo real; el
    estado NO se manda igual a todos (`vistaPara(jugador)` arma uno por jugador); tipos de mensaje nuevos.
- `vista` (cliente): `EstadoCliente` es el Subject y los observers son `PanelEncabezado`
  (jugadores, turno y tiempo), `PanelEstado`, `PanelMapaPropio`, `PanelMapaEnemigo` y
  `PanelNotificaciones`. `Tema` tiene los colores y letras de toda la ventana (estilo militar: fondo gris oliva,
  verde solo de acento, un color por estructura: cuartel caqui, radar cian, torre azul, depósito rojo; letra Consolas); los mapas se dibujan con `Graphics2D` y escalan con la ventana.
  `Iconos` dibuja cada celda (sin archivos de imagen): un ícono por estructura, su ruina con
  fuego cuando está destruida, un círculo tachado para el vacío y niebla para lo oculto.
  `PanelNotificaciones` muestra tarjetas (franja de color, ícono de `Iconos.aviso`, título y detalle con hora).
  La consola tiene historial de comandos con las flechas arriba/abajo. Las actualizaciones que llegan
  desde el hilo del socket pasan por `SwingUtilities.invokeLater`.

## Pendiente de confirmar con el profe (supuestos mientras tanto)
- ¿Las estructuras tienen vida? Supuesto: caen de un solo golpe.
- Depósito (decidido con Dylan): cada depósito activo sube el **poder** de los drones, hasta
  `topeDepositos` (3). Con 1 depósito los drones son los del enunciado; con 0 hacen menos daño.
  Bomb: +1 vecina por depósito extra (sin depósito, 25 % de desvío). Explosive: 5/9/13/21 celdas.
  Sniper: 50/80/90/100 % de precisión. MultiShot: 2/3/4/5 disparos. Lo decide cada subclase de
  `Drone` con su campo `poder` (polimorfismo).
- Cuartel (decisión de Dylan, se aparta del enunciado): si se pierden todos, se puede reconstruir en
  batalla con `place cuartel x y` por `costoReconstruirCuartel` (40). Esa celda vuelve a la niebla del rival.
- Máximo de drones por jugador: `maxDronesPorTurno` (3) por turno.
- Score: +100 por estructura destruida, +10 por celda vacía atacada.
- Fin: gana quien destruye todas las estructuras del rival, o el rival hace `surrender` (en
  preparación o batalla, sea o no su turno), o el rival se desconecta (en preparación o batalla).
  Si se llega a `maxTurnos` (60, sumando los dos), gana el de más score; con el mismo score, empate.
  Al terminar, cada uno ve la base completa del rival, el servidor manda `FIN` y desconecta a los
  dos, y crea una `Partida` nueva (el servidor sigue abierto para otra partida).
- `move droneId x y` aparece en Command, pero no se define cómo funciona. Supuesto: los drones atacan al enviarse, así que `ComandoMove` (solo en el cliente) valida el formato y explica que no hay drones que mover.
- La torre es necesaria para "drones de largo alcance". Supuesto: solo para el Sniper.
- Sniper: parte de (x,y) y avanza hasta 6 celdas en la dirección; golpea la PRIMERA estructura
  activa que encuentra (si no hay, la última celda). Si falla (20 %), se desvía a una vecina al azar.
- Niebla: toda celda atacada se revela para el atacante. El MultiShot "elimina niebla" porque
  ataca 3 celdas al azar (sin impactar) y las revela; no tiene un efecto aparte.
- Tiempo por turno (`segundosPorTurno`): al agotarse, el turno pasa solo.
- Scan: el rival no se entera; no termina el turno. Lo revelado se ve con su estado actual
  (si escaneaste una torre y luego la destruyes, aparece su ruina).
- Radar: además del scan, cuando te atacan y tienes radar te avisa "Tu radar detecta un dron enemigo".
- Mapas: decidido (Dylan) como cuadrícula gráfica (`PanelMapa`, dibujada con `Iconos`). Tamaño de 5 a 15.
  `status` también los muestra en texto en la consola.
- ¿Cuánto mide cada estructura? Supuesto: 1 celda. Tope de estructuras por jugador: `maxEstructuras` (8).
- Coordenadas: `x` = columna, `y` = fila, empezando en 0.
- Energía: se acumula entre turnos (+`energiaPorTurno`) hasta `energiaMaxima`. Inicial 40, +30, tope 60.
  El primer turno de cada jugador empieza con la inicial (los dos parejos); se recarga desde el segundo.
- Multishot: acepta `send multishot` y también `send multishot x y` (el formato del enunciado); las x y no se usan.
- Sniper: el paso 0 es la celda de salida; avanza hasta `alcanceSniper` (6) celdas más allá.
- Nombres: de 1 a 15 caracteres, solo letras, números, `_` y `-` (`GameConfig.problemaNombre`); los valida el
  cliente y también el servidor (RECHAZO con el motivo). Así un nombre no se dibuja como HTML en la ventana.
- Chat: máximo 200 caracteres (`GameConfig.MAX_LARGO_CHAT`): el cliente avisa y el servidor recorta por si acaso.
- Si se pierde la conexión, el encabezado muestra `[ DESCONECTADO ]` y detiene el tiempo
  (`EscuchaCliente.desconectado` -> `ObservadorEstado.desconectado`); tras un FIN se deja el resultado.

## Plan
1. [x] Estructura inicial: paquetes, `.gitignore`, Java 17.
2. [x] Paquete `red` desde Zombie Escape: 2 jugadores, chat funcionando (`MainServidor` y `MainCliente`).
3. [x] Consola (`textField` + `textArea`) + Command: `help` y `chat`.
4. [x] `GameConfig` + modelo (`Mapa`, `Celda`, `Jugador`, `Partida`).
5. [x] Fase de preparación: `place` y `LISTO`.
6. [x] Drones con Factory Method + turnos y energía.
7. [x] `scan` + niebla de guerra (`VistaJugador` por jugador).
8. [x] Observer: paneles y notificaciones.
9. [x] Interfaz gráfica: tema oscuro, encabezado con turno y tiempo, mapas dibujados, historial.
10. [x] Efectos de las estructuras, fin del juego y `surrender`.
11. [ ] Pruebas en 2 computadoras + diagrama de clases final (diagrama listo en `docs/diagrama-clases.puml`, `.png` y `.svg`; falta la prueba en 2 PCs).

- Todo se sigue controlando por comandos (nada con mouse ni botones).

Actualizar este plan (marcar `[x]`) en el mismo commit en que se termina cada paso.

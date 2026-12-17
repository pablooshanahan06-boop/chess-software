# chess-software

Sistema de salas para jugar al ajedrez entre dos usuarios, con un **frontend** y un **backend**
separados, y arquitectura hexagonal en ambos.

Proyecto de Ingeniería de Software 2 · Escuela de Ingeniería Informática · ULPGC.

![Partida en curso](docs/capturas/03-partida.png)

## Índice

1. [Objetivo de la entrega](#1-objetivo-de-la-entrega)
2. [Cómo compilar y ejecutar](#2-cómo-compilar-y-ejecutar)
3. [Estructura de la entrega y clases principales](#3-estructura-de-la-entrega-y-clases-principales)
4. [Arquitectura de sistemas](#4-arquitectura-de-sistemas)
5. [Arquitectura hexagonal del backend](#5-arquitectura-hexagonal-del-backend)
6. [Arquitectura hexagonal ligera del frontend](#6-arquitectura-hexagonal-ligera-del-frontend)
7. [Modelo de datos](#7-modelo-de-datos)
8. [Cómo se conectan los usuarios](#8-cómo-se-conectan-los-usuarios)
9. [Idea propia: reproducir partidas registradas](#9-idea-propia-reproducir-partidas-registradas)
10. [Capturas](#10-capturas)
11. [Verificación](#11-verificación)
12. [Límites conocidos](#12-límites-conocidos)
13. [Teoría de IS2 aplicada](#13-teoría-de-is2-aplicada)

## 1. Objetivo de la entrega

- Un frontend con tablero de ajedrez donde crear una sala, unirse a una existente, jugar y
  reproducir partidas ya terminadas.
- Un backend ejecutable por separado que coordina usuarios, salas y partidas, valida los
  movimientos con las reglas del ajedrez y registra las partidas para poder consultarlas después.
- Un mecanismo para poner en contacto a dos usuarios: un código de sala de 6 caracteres y una
  lista de salas que esperan rival.
- Arquitectura hexagonal en las dos aplicaciones: el dominio y los casos de uso en el centro, y
  la red, los ficheros y la interfaz como adaptadores.

## 2. Cómo compilar y ejecutar

### 2.1. Dependencias

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | **21** | Compilar y ejecutar el backend |
| Maven | 3.9.9, vía Maven Wrapper | No hace falta instalarlo: `mvnw` lo descarga |
| JUnit | 5.10.2 | Pruebas del backend (única dependencia de Maven, solo en `test`) |
| Node.js | 20 o superior (probado con 24) | Frontend |
| Vite, React, Tailwind CSS | 8, 19, 4 | Frontend (se instalan con `npm install`) |
| Vitest | 5 | Pruebas del frontend |

El backend no tiene dependencias en tiempo de ejecución: el servidor HTTP es el `jdk.httpserver`
que viene con el JDK y el JSON se lee y escribe con una clase propia.

### 2.2. Backend

Desde la carpeta `backend/`:

```bash
# Linux / macOS / Git Bash
./mvnw test                       # 103 pruebas
./mvnw package -DskipTests        # genera target/chess-backend.jar
java -jar target/chess-backend.jar        # puerto 8080
java -jar target/chess-backend.jar 9000   # otro puerto

# Windows (cmd o PowerShell): igual, pero con mvnw.cmd
mvnw.cmd test
mvnw.cmd package -DskipTests
```

Si `java` no está en el `PATH`, define antes `JAVA_HOME` apuntando a un JDK 21.

| Configuración | Cómo | Por defecto |
|---|---|---|
| Puerto | primer argumento o variable `CHESS_PORT` | `8080` |
| Carpeta de datos | variable `CHESS_DATA` | `data/` desde donde se ejecuta (`backend/data/`, fuera de git) |

No hay base de datos que instalar: los datos se guardan en ficheros JSON Lines dentro de la carpeta
de datos (`users.jsonl`, `rooms.jsonl`, `games.jsonl`, `moves.jsonl`), que se crea sola. Las partidas
siguen ahí después de reiniciar el servidor.

### 2.3. Frontend

Con el backend arrancado, desde la carpeta `frontend/`:

```bash
npm install     # solo la primera vez
npm run dev     # abre http://localhost:5173
npm test        # 20 pruebas con Vitest
npm run build   # versión de producción en dist/
```

El frontend llama a `http://localhost:8080`. Si el backend está en otro puerto, copia `.env.example`
a `.env` y cambia `VITE_API_URL`.

Para jugar en el mismo ordenador abre dos ventanas, una de ellas de incógnito (o dos pestañas: cada
pestaña es un jugador distinto porque el usuario se guarda en `sessionStorage`). Uno crea la sala y
le pasa el código al otro.

## 3. Estructura de la entrega y clases principales

```
chess-software/
├── backend/                 Java 21 + Maven, servidor HTTP en el puerto 8080
│   ├── pom.xml
│   └── src/main/java/es/ulpgc/chess/
│       ├── domain/          reglas del ajedrez y modelo: sin dependencias
│       ├── application/     casos de uso, puertos, comandos y eventos
│       ├── infrastructure/  adaptadores: HTTP, SSE, ficheros JSONL, memoria, log
│       └── bootstrap/       ChessApp (raíz de composición) y Main
├── frontend/                Vite + React + Tailwind, interfaz en el puerto 5173
│   └── src/
│       ├── domain/          fen.js
│       ├── application/     gameService.js (puerto) y useCases.js
│       ├── adapters/        httpGameService.js y fakeGameService.js
│       ├── ui/              Board, Lobby, Room, Replay, App
│       └── composition/     app.js
├── docs/capturas/           capturas del README
└── README.md
```

| Clase o módulo | Responsabilidad |
|---|---|
| `domain.Position`, `Board`, `Square`, `Piece`, `Move` | Estado inmutable del tablero; aplicar un movimiento devuelve una posición nueva |
| `domain.movement.MovementRule` y una regla por pieza | Movimientos posibles de cada pieza (polimorfismo) |
| `domain.rules.ChessRules`, `LegalMoves`, `CheckDetector`, `CastlingMoves`, `GameStatusResolver` | Legalidad, jaque, enroque, captura al paso, coronación, mate y ahogado |
| `domain.game.Game`, `domain.room.Room`, `domain.user.User` | Partida (turnos, jugadores, final), sala y usuario |
| `application.usecase.*UseCase` | Un caso de uso por acción: registrar, crear sala, unirse, listar, jugar, consultar, historial, línea temporal |
| `application.port.in` / `port.out` | Contratos de entrada (lo que ofrece la aplicación) y de salida (lo que necesita) |
| `infrastructure.file.Jsonl*` | Persistencia en ficheros JSON Lines |
| `infrastructure.http.*` | Servidor, router, un `Endpoint` por ruta, errores |
| `infrastructure.http.sse.RoomEventStream`, `infrastructure.events.RoomBroadcaster` | Avisos en tiempo real por sala |
| `bootstrap.ChessApp` | Crea y conecta todas las piezas |
| `frontend/src/application/useCases.js` | Casos de uso de la interfaz, sin React ni red |
| `frontend/src/adapters/httpGameService.js` | Único sitio del frontend con `fetch` y `EventSource` |

## 4. Arquitectura de sistemas

```
 Navegador (jugador A)          Navegador (jugador B)
 ┌───────────────────┐          ┌───────────────────┐
 │ Frontend React    │          │ Frontend React    │
 │ localhost:5173    │          │ localhost:5173    │
 └──┬─────────────▲──┘          └──┬─────────────▲──┘
    │ HTTP + JSON │ SSE (avisos)   │             │
    ▼             │                ▼             │
 ┌───────────────────────────────────────────────────┐
 │ Backend Java · localhost:8080                     │
 │ API REST (jdk.httpserver) + Server-Sent Events    │
 └───────────────────────┬───────────────────────────┘
                         │ lectura al arrancar, escritura en cada cambio
                         ▼
 ┌───────────────────────────────────────────────────┐
 │ Carpeta data/ · JSON Lines                        │
 │ users.jsonl  rooms.jsonl  games.jsonl  moves.jsonl│
 └───────────────────────────────────────────────────┘
```

- **Frontend:** muestra el tablero y recoge los clics. No valida reglas ni guarda partidas: todo se
  le pide al backend. Nunca toca los ficheros de datos.
- **Backend:** la única fuente de verdad. Valida cada movimiento, guarda y avisa a la sala.
- **Base de datos:** ficheros JSON Lines detrás de un puerto (`GameRepository`, `MoveLog`…). Cambiarla
  por SQL sería escribir otro adaptador, sin tocar los casos de uso.
- **Comunicación:** peticiones HTTP con JSON para todas las acciones, y una conexión Server-Sent
  Events por sala para que el backend avise de que el rival ha entrado o ha movido.

### 4.1. Contrato HTTP

Todas las peticiones y respuestas son JSON. No hay autenticación: cada petición indica qué usuario
la hace con su `id` (ver [límites conocidos](#12-límites-conocidos)).

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| `POST` | `/users` | `{"nickname": "Ana"}` | `201` usuario `{id, nickname}` |
| `POST` | `/rooms` | `{"host": "<id>", "name": "opcional"}` | `201` sala con su `code` de 6 caracteres |
| `GET` | `/rooms` | | `200` salas que esperan rival, la más nueva primero |
| `POST` | `/rooms/join` | `{"guest": "<id>", "code": "HZLBFH"}` | `200` sala con el `gameId` de la partida |
| `GET` | `/games/{id}` | | `200` partida: `fen`, `turn`, `status`, `moveCount`, `winner` |
| `POST` | `/games/{id}/moves` | `{"player": "<id>", "from": "e2", "to": "e4", "promotion": "QUEEN"}` | `200` partida actualizada |
| `GET` | `/games/{id}/moves` | | `200` jugadas en orden |
| `GET` | `/games/{id}/timeline` | | `200` posición (`fen`) tras cada jugada, desde la inicial: `[{ply, fen}]` |
| `GET` | `/rooms/{id}/events` | | Conexión abierta (Server-Sent Events) con los avisos de la sala |

El anfitrión juega con blancas y el invitado con negras. `promotion` solo hace falta al coronar
(`QUEEN`, `ROOK`, `BISHOP` o `KNIGHT`). `status` puede ser `IN_PROGRESS`, `CHECK`, `CHECKMATE` o `STALEMATE`.

### 4.2. Avisos en tiempo real

`GET /rooms/{id}/events` deja la conexión abierta y envía un aviso cada vez que el rival entra en la
sala (`PLAYER_JOINED`) o alguien mueve (`MOVE_PLAYED`). Cada 15 segundos manda un comentario
`: ping` para que la conexión no se corte por inactividad.

```
event: MOVE_PLAYED
data: {"type":"MOVE_PLAYED","roomId":"…","gameId":"…","moveNumber":1}
```

El aviso no lleva el tablero: el frontend vuelve a pedir `GET /games/{id}`, así el backend es la
única fuente de verdad y nadie mantiene una copia que pueda desincronizarse.

### 4.3. Errores

Siempre llegan como `{"error": "mensaje"}`:

| Código | Cuándo | Ejemplo de mensaje |
|---|---|---|
| `400` | Petición mal formada o datos incompletos | `Falta el campo "to"`, `Nombre de casilla no válido: z9` |
| `403` | No juegas en esa partida | `No juegas en esta partida` |
| `404` | No existe el usuario, la sala, la partida o la ruta | `No existe la partida abc` |
| `409` | Las reglas no lo permiten | `Movimiento ilegal: e7e4`, `No es tu turno`, `La partida ya ha terminado` |
| `500` | Error inesperado (no se muestran detalles internos) | `Error interno del servidor` |

Si el servidor no responde, el frontend muestra "No se puede conectar con el servidor". Si se corta
la conexión de avisos en mitad de una partida, la sala muestra un aviso y, al volver la conexión,
pide de nuevo la partida para recuperar las jugadas que se hayan perdido.

## 5. Arquitectura hexagonal del backend

```
            adaptadores de entrada                         adaptadores de salida
   ┌──────────────────────────────┐                ┌───────────────────────────────────┐
   │ infrastructure.http          │                │ infrastructure.file               │
   │  ChessHttpServer, Router,    │                │  JsonlUserRepository, JsonlRoom…, │
   │  *Endpoint, ErrorMapper      │   port.in      │  JsonlGameRepository, JsonlMoveLog│
   │ infrastructure.http.sse      │ ─────────────▶ │ infrastructure.log                │
   │  RoomEventStream             │                │  LoggingMoveLog (decorador)       │
   └──────────────────────────────┘                │ infrastructure.events             │
                  │                                │  RoomBroadcaster                  │
                  ▼                                │ infrastructure.memory             │
   ┌───────────────────────────────────────┐       │  UuidIdGenerator, RandomRoomCode… │
   │ application                           │       └───────────────────────────────────┘
   │  usecase: RegisterUser, CreateRoom,   │                     ▲
   │  JoinRoom, ListOpenRooms, PlayMove,   │      port.out       │
   │  GetGame, GetHistory, GetTimeline     │ ────────────────────┘
   │  ┌─────────────────────────────────┐  │
   │  │ domain                          │  │
   │  │  Position, Board, Move, Game,   │  │
   │  │  Room, User, ChessRules…        │  │
   │  └─────────────────────────────────┘  │
   └───────────────────────────────────────┘
```

| Pieza | Paquete | Ejemplos |
|---|---|---|
| Dominio | `domain`, `domain.game`, `domain.room`, `domain.user`, `domain.movement`, `domain.rules` | `Position`, `Game.play`, `Room.join`, `ChessRules.isLegal` |
| Puertos de entrada | `application.port.in` | `CreateRoom`, `JoinRoom`, `PlayMove`, `GetHistory`, `GetTimeline` |
| Casos de uso | `application.usecase` | `PlayMoveUseCase`: busca la partida, la juega, la guarda, registra la jugada y avisa |
| Puertos de salida | `application.port.out` | `GameRepository`, `RoomRepository`, `UserRepository`, `MoveLog`, `EventPublisher`, `IdGenerator`, `RoomCodeGenerator` |
| Adaptadores de entrada | `infrastructure.http`, `infrastructure.http.endpoint`, `infrastructure.http.sse` | `PlayMoveEndpoint`, `Router`, `RoomEventStream` |
| Adaptadores de salida | `infrastructure.file`, `infrastructure.memory`, `infrastructure.log`, `infrastructure.events` | `JsonlGameRepository`, `InMemoryGameRepository`, `LoggingMoveLog`, `RoomBroadcaster` |
| Configuración | `bootstrap` | `ChessApp` elige los adaptadores y los inyecta por constructor |

Reglas que se cumplen:

- El dominio no importa nada de `application` ni de `infrastructure`.
- Los casos de uso solo conocen interfaces de `port.out`: no saben que hay HTTP ni ficheros.
  `GameFlowTest` los ejecuta con repositorios en memoria y dobles hechos con clases anónimas.
- Los endpoints traducen JSON a comandos (`PlayMoveCommand`) y el resultado a JSON (`Views`). El
  modelo de partida no sabe nada de JSON.
- Cambiar los ficheros por otra base de datos solo requiere otro adaptador y cambiar `ChessApp`.

## 6. Arquitectura hexagonal ligera del frontend

```
   UI (adaptador de entrada)        Casos de uso             Puerto            Adaptadores
 ┌───────────────────────────┐   ┌──────────────────┐   ┌──────────────┐   ┌──────────────────────┐
 │ Lobby.jsx  Room.jsx       │──▶│ useCases.js      │──▶│ GameService  │◀──│ httpGameService.js   │──▶ backend
 │ Replay.jsx Board.jsx      │   │ selectSquare     │   │ (contrato en │   │ fakeGameService.js   │   (tests)
 └───────────────────────────┘   │ describeGame     │   │ gameService) │   └──────────────────────┘
                                 └──────────────────┘   └──────────────┘
          domain/fen.js: leer el FEN, colores, coronación         composition/app.js: elige el adaptador
```

| Pieza | Fichero | Qué hace |
|---|---|---|
| Dominio | `src/domain/fen.js` | Convierte el FEN del backend en un tablero de 8×8; sabe de colores y coronación |
| Puerto de servicio | `src/application/gameService.js` | Lista de operaciones que el frontend necesita del backend y `assertGameService`, que comprueba al arrancar que un adaptador las implementa todas |
| Casos de uso | `src/application/useCases.js` | `register`, `createRoom`, `joinRoom`, `play`, `loadReplay`, `watchRoom` (validan y llaman al puerto) y `selectSquare`, `describeGame` (funciones puras) |
| Adaptador HTTP | `src/adapters/httpGameService.js` | Implementa el puerto con `fetch` y `EventSource` |
| Doble de prueba | `src/adapters/fakeGameService.js` | Implementa el mismo puerto en memoria |
| UI | `src/ui/*.jsx` | Componentes React: pintan y llaman a los casos de uso |
| Composición | `src/composition/app.js` | Único sitio que decide qué adaptador se usa |

Ningún componente construye peticiones de red: `fetch` y `EventSource` solo aparecen en
`httpGameService.js`. Por eso los tests de `test/useCases.test.js` ejecutan todos los casos de uso
con `createFakeGameService()` sin servidor, cumpliendo el criterio de que el adaptador de
comunicación sea sustituible por un doble de prueba.

## 7. Modelo de datos

| Entidad | Campos | Notas |
|---|---|---|
| `User` | `id`, `nickname` | El apodo tiene entre 2 y 20 caracteres |
| `Room` | `id`, `code`, `name`, `host`, `guest`, `game`, `createdAt` | `code`: 6 letras o números, sin los que se confunden (`I`, `O`, `0`, `1`). Espera rival mientras `guest` es nulo |
| `Game` | `id`, `room`, `white`, `black`, `position` (FEN), `status`, `moveCount`, `startedAt` | El ganador se deduce: en jaque mate gana quien hizo la última jugada |
| `MoveRecord` | `game`, `number`, `player`, `from`, `to`, `promotion`, `playedAt` | Una línea por jugada: es el histórico de la partida |

Estados de partida: `IN_PROGRESS`, `CHECK`, `CHECKMATE`, `STALEMATE`.

**Cómo se guarda.** Cada entidad tiene su fichero JSON Lines: un objeto JSON por línea. Los
ficheros solo crecen (se añade al final). Cuando una sala o una partida cambia se añade una línea
nueva con su estado completo, y al arrancar se leen todas y gana la última de cada `id`. Así, si el
programa se corta a mitad de una escritura, como mucho se pierde la última línea.

```json
{"id":"3c05…","room":"fcb0…","white":"8f83…","black":"d215…","fen":"rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3","status":"IN_PROGRESS","moves":"1","startedAt":"2026-12-16T14:03:38.302Z"}
{"game":"3c05…","number":"1","player":"8f83…","from":"e2","to":"e4","promotion":null,"playedAt":"2026-12-16T14:03:38.339Z"}
```

## 8. Cómo se conectan los usuarios

1. Cada jugador escribe un apodo (`POST /users`).
2. Uno crea una sala (`POST /rooms`). El backend genera un **código de 6 caracteres** y la sala
   aparece en la lista de **salas esperando rival**. El creador ve "Esperando rival…" y queda
   escuchando los avisos de la sala.
3. El otro se une escribiendo el código o pulsando **Jugar** en la lista (`POST /rooms/join`).
   El backend crea la partida: el anfitrión juega con blancas y el invitado con negras.
4. El anfitrión recibe el aviso `PLAYER_JOINED` y el tablero aparece solo, sin recargar.
5. Cada jugada se envía con `POST /games/{id}/moves`. El rival recibe `MOVE_PLAYED` y pide la
   partida actualizada.

No se puede entrar en una sala propia ni en una sala completa (`409`). Si dos personas intentan
entrar a la vez, `JoinRoomUseCase` está sincronizado y solo una lo consigue.

## 9. Idea propia: reproducir partidas registradas

Cualquier partida guardada se puede volver a ver jugada a jugada, aunque el servidor se haya
reiniciado. Se abre desde **Partidas registradas** en el vestíbulo, o con **Ver repetición** al
terminar una partida. Un deslizador y los botones (o las flechas ← →) avanzan y retroceden.

**Por qué esta idea.** El enunciado pide registrar las partidas "para poder consultarlas después".
Una lista de jugadas en texto cumple, pero verla sobre el tablero es mucho más útil. Además encaja
con el diseño: el backend no guarda posiciones, solo el registro de jugadas (`moves.jsonl`), y la
posición se *calcula* a partir de ese registro. Reproducir una partida sale casi gratis.

**Cómo está hecha.**

| Capa | Pieza | Qué hace |
|---|---|---|
| Aplicación | `PositionTimeline implements Iterable<Position>` | Su iterador empieza en `Position.initial()` y cada `next()` aplica la siguiente jugada. Es el patrón **Iterator**: se recorre con un `for-each` sin saber cómo se calculan las posiciones. |
| Aplicación | `GetTimelineUseCase` | Construye la línea temporal a partir del historial (`GetHistory`). |
| Infraestructura | `TimelineEndpoint` | `GET /games/{id}/timeline`: recorre la línea temporal y devuelve el FEN de cada paso. |
| Frontend | `useCases.loadReplay` y `Replay.jsx` | Une cada posición con la jugada que llevó a ella y la pinta con el mismo `Board`. |

**Memoria.** Cada paso crea un `Position` nuevo porque las posiciones son inmutables. Una partida
tiene del orden de 80 jugadas, y las posiciones que ya se han enviado dejan de estar referenciadas,
así que el recolector de basura las libera. A cambio no hay estado compartido y el código es más
simple. El iterador no guarda la lista de posiciones: solo la actual y cuántas lleva.

## 10. Capturas

Capturas reales de dos jugadores (Ana y Luis) en dos pestañas contra el mismo backend.

| | |
|---|---|
| **Vestíbulo de Luis.** La sala de Ana aparece en "Salas esperando rival" y Luis escribe su código. ![Vestíbulo](docs/capturas/01-vestibulo.png) | **Sala de Ana** recién creada, esperando rival con el código a la vista. ![Sala esperando](docs/capturas/02-sala-esperando.png) |
| **Tablero en juego** desde las blancas: última jugada marcada, turno e historial. ![Partida](docs/capturas/03-partida.png) | **Movimiento ilegal** desde las negras (tablero girado): el backend responde `409` y se muestra el mensaje. ![Movimiento ilegal](docs/capturas/04-movimiento-ilegal.png) |
| **Jaque mate** visto por el perdedor, con el historial completo de la partida registrada. ![Jaque mate](docs/capturas/05-jaque-mate.png) | **Reproducción** de la partida registrada, parada en la jugada 5 de 7. ![Reproducción](docs/capturas/06-reproduccion.png) |
| **Conexión perdida:** con el backend apagado la sala avisa; al volver, el aviso desaparece y la partida sigue. ![Desconexión](docs/capturas/07-desconexion.png) | |

## 11. Verificación

### 11.1. Pruebas automatizadas

| Dónde | Cómo | Qué cubren |
|---|---|---|
| Backend | `./mvnw test` → **103 pruebas** | Movimiento de cada pieza, jaque, enroque, captura al paso, coronación, mate y ahogado (`domain.*`); flujo de casos de uso con dobles (`GameFlowTest`, `EventsTest`); `PositionTimeline`; persistencia con reinicio (`PersistenceTest`); decorador de log; router y errores; API HTTP y SSE con el servidor real en un puerto libre (`HttpApiTest`, `RoomEventsTest`) |
| Frontend | `npm test` → **20 pruebas** | Lectura del FEN; casos de uso con `createFakeGameService()` (registro, salas, jugadas, avisos, desconexión, reproducción); que el adaptador HTTP y el falso cumplen el puerto |

### 11.2. Comprobaciones manuales

Hechas desde una copia limpia del repositorio (`git clone` en otra carpeta, siguiendo solo este README):

| Comprobación | Resultado |
|---|---|
| Compilar y arrancar backend y frontend desde cero | `mvnw package` y `npm install` sin errores; el frontend se conecta al puerto 8080 |
| Crear una sala, unir dos usuarios y registrar varios movimientos | Dos pestañas (Ana y Luis), mate del pastor en 7 jugadas. Capturas 01 a 05 |
| Conectar dos frontends a la misma sala | Cada jugada aparece en la otra pestaña sin recargar (avisos SSE) |
| Consultar el histórico | `GET /games/{id}/moves` devuelve las 7 jugadas; la pantalla de reproducción las recorre |
| Movimiento o petición inválida | Ver tabla de abajo y captura 04 |
| Sustituir un adaptador por un doble | Backend: `GameFlowTest` usa repositorios en memoria. Frontend: `fakeGameService.js` en los tests |
| Reiniciar el backend | Tras apagarlo y arrancarlo con la misma carpeta de datos, la partida se reproduce entera |
| Usuario desconectado | Con el backend apagado la sala muestra el aviso (captura 07); al arrancarlo de nuevo desaparece y las jugadas siguen ahí |

### 11.3. Ejemplo con curl y casos de error

Con el backend en el puerto 8080 (Git Bash; cambia los `id` por los que devuelva el servidor):

```bash
curl -X POST localhost:8080/users -d '{"nickname":"Ana"}'          # {"id":"<ana>","nickname":"Ana"}
curl -X POST localhost:8080/users -d '{"nickname":"Luis"}'         # {"id":"<luis>",...}
curl -X POST localhost:8080/rooms -d '{"host":"<ana>"}'            # {..."code":"QC4HE5"...}
curl -X POST localhost:8080/rooms/join -d '{"guest":"<luis>","code":"QC4HE5"}'   # {..."gameId":"<g>"}
curl -X POST localhost:8080/games/<g>/moves -d '{"player":"<ana>","from":"e2","to":"e4"}'
curl localhost:8080/games/<g>/moves                                # histórico
curl -N localhost:8080/rooms/<roomId>/events                       # avisos en directo
```

Respuestas a peticiones inválidas, comprobadas a mano y en `HttpApiTest`:

| Petición | Código | Respuesta |
|---|---|---|
| Luis mueve cuando le toca a Ana | `409` | `{"error":"No es tu turno"}` |
| Ana mueve `e2` a `e5` | `409` | `{"error":"Movimiento ilegal: e2e5"}` |
| Mover tras el jaque mate | `409` | `{"error":"La partida ya ha terminado"}` |
| Un usuario que no juega mueve | `403` | `{"error":"No juegas en esta partida"}` |
| Casilla `z9` | `400` | `{"error":"Nombre de casilla no válido: z9"}` |
| Falta el campo `to` | `400` | `{"error":"Falta el campo \"to\""}` |
| JSON roto | `400` | `{"error":"El cuerpo no es un JSON válido: …"}` |
| `GET /games/no-existe` | `404` | `{"error":"No existe la partida no-existe"}` |
| Ruta desconocida | `404` | `{"error":"No existe la ruta GET /no-existe"}` |
| Unirse a tu propia sala | `409` | `{"error":"No puedes unirte a tu propia sala: comparte el código con otro jugador"}` |

## 12. Límites conocidos

**Reglas de ajedrez.** Se validan todas las reglas de movimiento: cada pieza, no dejar al propio
rey en jaque, enroque (derecho vigente, camino libre, sin estar en jaque ni pasar por casillas
atacadas), captura al paso, coronación a cualquier pieza, jaque mate y ahogado.
No se implementan, por decisión de alcance:

- tablas por triple repetición, por la regla de los 50 movimientos o por material insuficiente;
- tablas por acuerdo y rendirse;
- reloj.

Una partida en la que solo quedan los reyes sigue abierta hasta que los jugadores la abandonen.

**Usuarios.** No hay contraseñas ni sesiones: el `id` del usuario va en cada petición. Quien
conozca el `id` de otro podría mover por él. Para un proyecto de clase en red local es aceptable;
la solución sería un token por usuario en una cabecera. El usuario se guarda en `sessionStorage`,
así que al cerrar la pestaña se pierde (la partida sigue guardada en el backend).

**Volver a una partida.** Si un jugador cierra la pestaña a mitad de partida, no hay pantalla para
volver a entrar en ella como jugador: solo puede verla en la reproducción. La lista de "Partidas
registradas" se guarda en el `localStorage` del navegador; desde otro navegador se abre una
partida pegando su identificador.

**Persistencia.** Los ficheros JSON Lines solo crecen y se leen enteros al arrancar. Para cientos
de partidas va bien; para miles convendría compactarlos o pasar a una base de datos (otro adaptador
de los mismos puertos).

**Concurrencia.** Un único proceso. `JoinRoomUseCase` y `PlayMoveUseCase` están sincronizados, así
que dos peticiones a la vez no se pisan. No está pensado para varias instancias del backend
compartiendo la misma carpeta de datos.

**Comunicación.** Los avisos usan Server-Sent Events (solo del servidor al navegador); las jugadas
van por HTTP normal. Si la conexión de avisos se corta, el navegador reintenta solo y el frontend
vuelve a pedir la partida al reconectar. El backend no sabe si un jugador se ha ido: la partida
simplemente espera su siguiente jugada.

## 13. Teoría de IS2 aplicada

| Tema | Dónde se aplica |
|---|---|
| Fundamentos de la OO | Pieza, casilla y tablero como abstracciones. Las reglas de movimiento comunes (`SlidingRule`, `StepRule`) se generalizan y cada pieza las especializa |
| Definición de clases | Métodos `static` de fábrica (`Board.initial()`, `Square.of("e4")`, `Position.initial()`); miembros de objeto para el estado de cada tablero |
| Diseño por contrato | Precondiciones en los constructores de los records (una casilla fuera del tablero lanza excepción). Las interfaces de los puertos como contrato |
| Polimorfismo | `MovementRule` con una implementación por pieza: el código que genera movimientos no sabe qué pieza es |
| Streams | `LegalMoves`: `flatMap` por pieza y `filter` para descartar los movimientos que dejan al rey en jaque |
| Cohesión y SRP | Un caso de uso por acción. `CheckDetector`, `LegalMoves`, `GameStatusResolver` y `MoveApplier` son clases separadas |
| Modularidad y acoplamiento | Inyección de dependencias por constructor; los casos de uso dependen de puertos (inversión de dependencias); el dominio no conoce nada de fuera |
| Clases internas y anónimas | Dobles de prueba de los puertos como clases anónimas en `GameFlowTest`; el iterador de `PositionTimeline` es una clase anónima |
| Patrones creacionales | **Factory Method**: `Square.of`, `Board.initial`, `GameEvent.movePlayed`. **Singleton**: no se usa; en su lugar `ChessApp` es una raíz de composición que crea una sola instancia de cada pieza y la inyecta, lo que permite probar con otras |
| Patrones estructurales | **Adapter**: los ficheros JSONL y `jdk.httpserver` detrás de puertos propios (`HttpInput` en lugar de `HttpExchange`). **Decorator**: `LoggingMoveLog` envuelve cualquier `MoveLog` y añade trazas sin cambiarlo |
| Patrones de comportamiento | **Command**: un `Endpoint` por ruta y un `Router` abierto a extensión (OCP): añadir una ruta es añadir una clase. **Observer**: `RoomBroadcaster` avisa a los `GameListener` de cada sala. **Null Object**: `EventPublisher.NONE`. **Iterator**: `PositionTimeline` |
| Gestión de la memoria | Las posiciones son inmutables: cada jugada crea un objeto nuevo en el heap y el recolector libera las que dejan de estar referenciadas. Se usa `int` y no `Integer` en las coordenadas de `Square` para no crear objetos |
| Pruebas | Tests primero en cada fase; JUnit 5 en el backend (incluido un servidor real en un puerto libre y `@TempDir` para la persistencia) y Vitest en el frontend |

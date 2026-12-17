# chess-software

Sistema de salas para jugar al ajedrez entre dos usuarios, con un **frontend** y un **backend**
separados, y arquitectura hexagonal en ambos.

Proyecto de Ingeniería de Software 2 · Escuela de Ingeniería Informática · ULPGC.

> En construcción. Este README se va completando a medida que avanza el proyecto.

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

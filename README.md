# chess-software

Sistema de salas para jugar al ajedrez entre dos usuarios, con un **frontend** y un **backend**
separados, y arquitectura hexagonal en ambos.

Proyecto de Ingeniería de Software 2 · Escuela de Ingeniería Informática · ULPGC.

> En construcción. Este README se va completando a medida que avanza el proyecto.

## 1. Objetivo de la entrega

- Un frontend con tablero de ajedrez donde crear una sala, unirse a una existente y jugar.
- Un backend ejecutable por separado que coordina salas y partidas, valida los movimientos
  y registra las partidas para poder consultarlas y reproducirlas después.
- Un mecanismo para poner en contacto a dos usuarios mediante un código de sala.

## 2. Cómo compilar y ejecutar

### 2.1. Dependencias

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 | Compilar y ejecutar el backend |
| Maven | 3.9.9, vía Maven Wrapper | No hace falta instalarlo: `mvnw` lo descarga |
| JUnit | 5.10.2 | Solo pruebas |
| Node.js | 20 o superior (probado con 24) | Frontend |
| Vite, React, Tailwind CSS | 8, 19, 4 | Frontend (se instalan con `npm install`) |
| Vitest | 5 | Pruebas del frontend |

### 2.2. Backend

Desde la carpeta `backend/`:

```bash
# Linux / macOS / Git Bash
./mvnw test

# Windows (cmd o PowerShell)
mvnw.cmd test
```

Si `java` no está en el `PATH`, define antes `JAVA_HOME` apuntando a un JDK 21.

Para arrancar el servidor:

```bash
./mvnw package -DskipTests        # genera target/chess-backend.jar
java -jar target/chess-backend.jar        # puerto 8080
java -jar target/chess-backend.jar 9000   # otro puerto
```

| Configuración | Cómo | Por defecto |
|---|---|---|
| Puerto | primer argumento o variable `CHESS_PORT` | `8080` |
| Carpeta de datos | variable `CHESS_DATA` | `data/` desde donde se ejecuta (`backend/data/`, fuera de git) |

Los datos se guardan en ficheros JSON Lines (`users.jsonl`, `rooms.jsonl`, `games.jsonl`, `moves.jsonl`),
así que las partidas siguen ahí después de reiniciar el servidor.

### 2.3. Contrato HTTP del backend

Todas las peticiones y respuestas son JSON. No hay autenticación: cada petición indica qué usuario
la hace con su `id` (ver límites conocidos).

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

**Avisos en tiempo real.** `GET /rooms/{id}/events` deja la conexión abierta y envía un aviso cada vez
que el rival entra en la sala (`PLAYER_JOINED`) o alguien mueve (`MOVE_PLAYED`):

```
event: MOVE_PLAYED
data: {"type":"MOVE_PLAYED","roomId":"…","gameId":"…","moveNumber":1}
```

El aviso no lleva el tablero: el frontend vuelve a pedir `GET /games/{id}`, así el backend es la
única fuente de verdad. Para verlo desde la terminal: `curl -N localhost:8080/rooms/<roomId>/events`.

**Errores.** Siempre llegan como `{"error": "mensaje"}`:

| Código | Cuándo | Ejemplo de mensaje |
|---|---|---|
| `400` | Petición mal formada | `Falta el campo "to"`, `Nombre de casilla no válido: z9` |
| `403` | No juegas en esa partida | `No juegas en esta partida` |
| `404` | No existe el usuario, la sala, la partida o la ruta | `No existe la partida abc` |
| `409` | Las reglas no lo permiten | `Movimiento ilegal: e7e4`, `No es tu turno` |
| `500` | Error inesperado (no se muestran detalles internos) | `Error interno del servidor` |

**Ejemplo con curl** (Git Bash; cambia los `id` por los que te devuelva el servidor):

```bash
curl -X POST localhost:8080/users -d '{"nickname":"Ana"}'
curl -X POST localhost:8080/users -d '{"nickname":"Luis"}'
curl -X POST localhost:8080/rooms -d '{"host":"<id de Ana>"}'
curl -X POST localhost:8080/rooms/join -d '{"guest":"<id de Luis>","code":"<código>"}'
curl -X POST localhost:8080/games/<gameId>/moves -d '{"player":"<id de Ana>","from":"e2","to":"e4"}'
curl localhost:8080/games/<gameId>
```

### 2.4. Frontend

Con el backend arrancado, desde la carpeta `frontend/`:

```bash
npm install     # solo la primera vez
npm run dev     # abre http://localhost:5173
npm test        # pruebas con Vitest
```

El frontend llama a `http://localhost:8080`. Si el backend está en otro puerto, copia `.env.example`
a `.env` y cambia `VITE_API_URL`.

Para jugar en el mismo ordenador abre dos ventanas, una de ellas de incógnito. Cada pestaña es un
jugador distinto: el usuario se guarda en `sessionStorage`. Uno crea la sala y le pasa el código de 6
caracteres al otro, que se une desde "Unirse con código" o desde la lista de salas abiertas.

**Arquitectura del frontend (hexagonal ligera).**

```
src/
├── domain/        fen.js: leer el FEN, colores y casillas (sin React ni red)
├── application/   gameService.js (puerto) y useCases.js (casos de uso de la interfaz)
├── adapters/      httpGameService.js (fetch y EventSource) y fakeGameService.js (doble de prueba)
├── ui/            Board, Lobby, Room, Replay y App: React
└── composition/   app.js: elige el adaptador
```

El único fichero que hace peticiones de red es `adapters/httpGameService.js`. Los componentes solo
llaman a los casos de uso, y los casos de uso solo conocen el puerto, por eso los tests los ejecutan
con `createFakeGameService()` sin servidor.

## 3. Estructura del repositorio

```
chess-software/
├── backend/    aplicación Java (Maven): servidor HTTP en el puerto 8080
├── frontend/   Vite + React + Tailwind: interfaz en el puerto 5173
├── docs/       capturas y material del README
└── README.md
```

## 4. Idea propia: reproducir partidas registradas

Cualquier partida guardada se puede volver a ver jugada a jugada, aunque el servidor se haya
reiniciado: se abre desde **Partidas registradas** en el vestíbulo, o con **Ver repetición** al
terminar una partida. Un deslizador y los botones (o las flechas ← →) avanzan y retroceden.

**Por qué esta idea.** El backend no guarda posiciones, solo el registro de jugadas
(`moves.jsonl`). La posición se *calcula* a partir de ese registro, así que reproducir una partida
sale casi gratis y aprovecha el diseño que ya había.

**Cómo está hecha.**

| Capa | Pieza | Qué hace |
|---|---|---|
| Aplicación | `PositionTimeline implements Iterable<Position>` | Su iterador empieza en `Position.initial()` y cada `next()` aplica la siguiente jugada. Es el patrón **Iterator**: se recorre con un `for-each` sin saber cómo se calculan las posiciones. |
| Aplicación | `GetTimelineUseCase` | Construye la línea temporal a partir del historial (`GetHistory`). |
| Infraestructura | `TimelineEndpoint` | `GET /games/{id}/timeline`: recorre la línea temporal y devuelve el FEN de cada paso. |
| Frontend | `useCases.loadReplay` y `Replay.jsx` | Une cada posición con la jugada que llevó a ella y la pinta con el mismo `Board`. |

**Memoria.** Cada paso crea un `Position` nuevo porque las posiciones son inmutables. Una partida
tiene del orden de 80 jugadas, y las posiciones que ya se han enviado dejan de estar referenciadas,
así que el recolector de basura las libera. A cambio no hay estado compartido y el código es más simple.
El iterador no se guarda la lista de posiciones: solo la actual y cuántas lleva.

**Límite.** Como no hay inicio de sesión, la lista de "Partidas registradas" se guarda en el
`localStorage` del navegador. Desde otro navegador se puede abrir cualquier partida pegando su
identificador.

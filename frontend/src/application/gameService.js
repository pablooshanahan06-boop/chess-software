// Puerto GameService: lo que el frontend necesita del backend, sin decir cómo se consigue.
// Lo implementan adapters/httpGameService.js (red de verdad) y adapters/fakeGameService.js (tests).
//
//   register(nickname)                          -> { id, nickname }
//   createRoom(hostId, name)                    -> sala { id, code, name, host, guest, gameId, waiting }
//   listRooms()                                 -> [sala]
//   joinRoom(guestId, code)                     -> sala con gameId
//   getGame(gameId)                             -> { id, roomId, white, black, fen, turn, status, moveCount, winner }
//   playMove(gameId, { player, from, to, promotion }) -> partida actualizada
//   getMoves(gameId)                            -> [{ number, player, from, to, promotion }]
//   getTimeline(gameId)                         -> [{ ply, fen }] desde la posición inicial
//   subscribe(roomId, onEvent)                  -> función para dejar de escuchar
//       onEvent recibe PLAYER_JOINED, MOVE_PLAYED y, si se corta o vuelve la conexión,
//       { type: 'DISCONNECTED' } o { type: 'CONNECTED' }
//
// Si algo falla, el método lanza un GameServiceError con el mensaje que da el backend.

export const GAME_SERVICE_METHODS = [
  'register', 'createRoom', 'listRooms', 'joinRoom',
  'getGame', 'playMove', 'getMoves', 'getTimeline', 'subscribe',
]

export class GameServiceError extends Error {
  constructor(message, status) {
    super(message)
    this.name = 'GameServiceError'
    this.status = status
  }
}

/** Comprueba al arrancar que un adaptador cumple el puerto (JavaScript no tiene interfaces). */
export function assertGameService(service) {
  const missing = GAME_SERVICE_METHODS.filter((m) => typeof service[m] !== 'function')
  if (missing.length > 0) {
    throw new Error(`El adaptador no implementa GameService: falta ${missing.join(', ')}`)
  }
  return service
}

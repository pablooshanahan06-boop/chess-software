import { GameServiceError } from '../application/gameService.js'

const INITIAL_FEN = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1'

/**
 * Doble de prueba del puerto GameService: todo en memoria, sin red.
 * No valida las reglas del ajedrez (eso es cosa del backend); solo turnos y jugadores.
 */
export function createFakeGameService() {
  const users = new Map()
  const rooms = new Map()
  const games = new Map()
  const moves = new Map()
  const listeners = new Map()
  let next = 1
  const newId = (prefix) => `${prefix}${next++}`

  function emit(roomId, event) {
    for (const listener of listeners.get(roomId) ?? []) listener(event)
  }

  function find(map, id, what) {
    if (!map.has(id)) throw new GameServiceError(`No existe ${what} ${id}`, 404)
    return map.get(id)
  }

  return {
    calls: [],

    async register(nickname) {
      this.calls.push(['register', nickname])
      const user = { id: newId('u'), nickname }
      users.set(user.id, user)
      return user
    },

    async createRoom(hostId, name) {
      this.calls.push(['createRoom', hostId, name])
      const host = find(users, hostId, 'el usuario')
      const room = {
        id: newId('r'), code: `ROOM${String(next).padStart(2, '0')}`, name: name ?? `Sala de ${host.nickname}`,
        host: hostId, guest: null, gameId: null, waiting: true,
      }
      rooms.set(room.id, room)
      return { ...room }
    },

    async listRooms() {
      return [...rooms.values()].filter((r) => r.waiting).map((r) => ({ ...r }))
    },

    async joinRoom(guestId, code) {
      this.calls.push(['joinRoom', guestId, code])
      const room = [...rooms.values()].find((r) => r.code === code)
      if (!room) throw new GameServiceError(`No existe la sala ${code}`, 404)
      if (!room.waiting) throw new GameServiceError('La sala ya está completa', 409)
      const game = {
        id: newId('g'), roomId: room.id, white: room.host, black: guestId,
        fen: INITIAL_FEN, turn: 'WHITE', status: 'IN_PROGRESS', moveCount: 0, winner: null,
      }
      games.set(game.id, game)
      moves.set(game.id, [])
      Object.assign(room, { guest: guestId, gameId: game.id, waiting: false })
      emit(room.id, { type: 'PLAYER_JOINED', roomId: room.id, gameId: game.id, moveNumber: 0 })
      return { ...room }
    },

    async getGame(gameId) {
      return { ...find(games, gameId, 'la partida') }
    },

    async playMove(gameId, move) {
      this.calls.push(['playMove', gameId, move])
      const game = find(games, gameId, 'la partida')
      if (move.player !== game.white && move.player !== game.black) {
        throw new GameServiceError('No juegas en esta partida', 403)
      }
      const turnPlayer = game.turn === 'WHITE' ? game.white : game.black
      if (move.player !== turnPlayer) throw new GameServiceError('No es tu turno', 409)
      game.moveCount += 1
      game.turn = game.turn === 'WHITE' ? 'BLACK' : 'WHITE'
      moves.get(gameId).push({ number: game.moveCount, ...move })
      emit(game.roomId, { type: 'MOVE_PLAYED', roomId: game.roomId, gameId, moveNumber: game.moveCount })
      return { ...game }
    },

    async getMoves(gameId) {
      return [...find(moves, gameId, 'la partida')]
    },

    /** El doble no calcula posiciones: repite el FEN inicial una vez por jugada. */
    async getTimeline(gameId) {
      const count = find(moves, gameId, 'la partida').length
      return Array.from({ length: count + 1 }, (_, ply) => ({ ply, fen: INITIAL_FEN }))
    },

    /** Simula que se corta (o vuelve) la conexión con el servidor. */
    setOnline(roomId, online) {
      emit(roomId, { type: online ? 'CONNECTED' : 'DISCONNECTED', roomId })
    },

    subscribe(roomId, onEvent) {
      if (!listeners.has(roomId)) listeners.set(roomId, new Set())
      listeners.get(roomId).add(onEvent)
      return () => listeners.get(roomId).delete(onEvent)
    },
  }
}

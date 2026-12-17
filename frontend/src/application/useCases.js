// Casos de uso de la interfaz. Reciben el puerto GameService y no saben nada de React ni de HTTP.
import { colorOf, isPromotion, pieceAt } from '../domain/fen.js'

const CODE_PATTERN = /^[A-Z0-9]{6}$/

export function createUseCases(service) {
  return {
    async register(nickname) {
      const clean = nickname.trim()
      if (clean.length === 0) throw new Error('Escribe un apodo')
      if (clean.length > 20) throw new Error('El apodo tiene como máximo 20 caracteres')
      return service.register(clean)
    },

    createRoom(user, name) {
      return service.createRoom(user.id, name.trim() || undefined)
    },

    listRooms() {
      return service.listRooms()
    },

    async joinRoom(user, code) {
      const clean = code.trim().toUpperCase()
      if (!CODE_PATTERN.test(clean)) throw new Error('El código tiene 6 letras o números')
      return service.joinRoom(user.id, clean)
    },

    loadGame(gameId) {
      return service.getGame(gameId)
    },

    loadMoves(gameId) {
      return service.getMoves(gameId)
    },

    play(user, gameId, move) {
      return service.playMove(gameId, { player: user.id, ...move })
    },

    /**
     * Reproducción de una partida registrada: une la posición de cada paso (timeline)
     * con la jugada que llevó a ella (historial). El paso 0 es la posición inicial, sin jugada.
     */
    async loadReplay(gameId) {
      const id = gameId.trim()
      if (id.length === 0) throw new Error('Escribe el identificador de la partida')
      const [game, timeline, moves] = await Promise.all([
        service.getGame(id), service.getTimeline(id), service.getMoves(id),
      ])
      const steps = timeline.map(({ ply, fen }) => ({ ply, fen, move: ply === 0 ? null : moves[ply - 1] }))
      return { game, steps }
    },

    /**
     * Escucha los avisos de la sala y los traduce para la interfaz:
     *   onChange(gameId)    hay que volver a pedir la partida (alguien entró o movió)
     *   onConnection(bool)  se ha cortado o ha vuelto la conexión con el servidor
     * Al reconectar también se pide la partida, por si hubo jugadas mientras tanto.
     * Devuelve la función para dejar de escuchar.
     */
    watchRoom(roomId, { onChange, onConnection }) {
      let online = true
      return service.subscribe(roomId, (event) => {
        if (event.type === 'DISCONNECTED') {
          if (online) onConnection(false)
          online = false
        } else if (event.type === 'CONNECTED') {
          if (!online) { onConnection(true); onChange(null) }
          online = true
        } else {
          onChange(event.gameId)
        }
      })
    },
  }
}

/**
 * Qué pasa al pulsar una casilla. Función pura: recibe la selección actual y devuelve
 * la nueva selección y, si toca, el movimiento a enviar. La legalidad la decide el backend.
 */
export function selectSquare({ board, myColor, selected, square, promotion = 'QUEEN' }) {
  if (board.turn !== myColor) return { selected: null, move: null }
  const mine = colorOf(pieceAt(board, square)) === myColor
  if (!selected) return { selected: mine ? square : null, move: null }
  if (square === selected) return { selected: null, move: null }
  if (mine) return { selected: square, move: null }
  const move = { from: selected, to: square }
  if (isPromotion(board, selected, square)) move.promotion = promotion
  return { selected: null, move }
}

const FINISHED = ['CHECKMATE', 'STALEMATE']

/** Texto del estado de la partida desde el punto de vista de quien mira. */
export function describeGame(game, user) {
  if (game.status === 'CHECKMATE') return game.winner === user.id ? '¡Jaque mate! Has ganado.' : 'Jaque mate. Has perdido.'
  if (game.status === 'STALEMATE') return 'Tablas por ahogado.'
  const myTurn = (game.turn === 'WHITE' ? game.white : game.black) === user.id
  const check = game.status === 'CHECK' ? 'Jaque. ' : ''
  return check + (myTurn ? 'Te toca mover.' : 'Turno del rival.')
}

export function isFinished(game) {
  return FINISHED.includes(game.status)
}

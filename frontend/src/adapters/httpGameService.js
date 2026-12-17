import { GameServiceError } from '../application/gameService.js'

/**
 * Adaptador HTTP del puerto GameService. Es el único sitio del frontend que usa fetch y EventSource.
 */
export function createHttpGameService(baseUrl = 'http://localhost:8080') {
  async function request(method, path, body) {
    let response
    try {
      response = await fetch(baseUrl + path, {
        method,
        headers: body ? { 'Content-Type': 'application/json' } : undefined,
        body: body ? JSON.stringify(body) : undefined,
      })
    } catch {
      throw new GameServiceError('No se puede conectar con el servidor', 0)
    }
    const data = await response.json().catch(() => ({}))
    if (!response.ok) {
      throw new GameServiceError(data.error ?? `Error ${response.status}`, response.status)
    }
    return data
  }

  return {
    register: (nickname) => request('POST', '/users', { nickname }),
    createRoom: (hostId, name) => request('POST', '/rooms', { host: hostId, name }),
    listRooms: () => request('GET', '/rooms'),
    joinRoom: (guestId, code) => request('POST', '/rooms/join', { guest: guestId, code }),
    getGame: (gameId) => request('GET', `/games/${gameId}`),
    playMove: (gameId, move) => request('POST', `/games/${gameId}/moves`, move),
    getMoves: (gameId) => request('GET', `/games/${gameId}/moves`),
    getTimeline: (gameId) => request('GET', `/games/${gameId}/timeline`),

    subscribe(roomId, onEvent) {
      const source = new EventSource(`${baseUrl}/rooms/${roomId}/events`)
      const handle = (message) => onEvent(JSON.parse(message.data))
      source.addEventListener('PLAYER_JOINED', handle)
      source.addEventListener('MOVE_PLAYED', handle)
      // EventSource reintenta solo; aquí solo se avisa de que la conexión se ha cortado o ha vuelto.
      source.onopen = () => onEvent({ type: 'CONNECTED', roomId })
      source.onerror = () => onEvent({ type: 'DISCONNECTED', roomId })
      return () => source.close()
    },
  }
}

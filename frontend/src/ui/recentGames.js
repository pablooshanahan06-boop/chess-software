// Partidas jugadas en este navegador, para poder volver a verlas después.
// El backend no tiene usuarios con contraseña, así que la lista se guarda en localStorage.
const KEY = 'chess-recent-games'
const MAX = 10

export function loadRecentGames() {
  try {
    return JSON.parse(localStorage.getItem(KEY)) ?? []
  } catch {
    return []
  }
}

export function rememberGame(gameId, roomName) {
  const others = loadRecentGames().filter((g) => g.gameId !== gameId)
  const games = [{ gameId, roomName, savedAt: new Date().toISOString() }, ...others].slice(0, MAX)
  localStorage.setItem(KEY, JSON.stringify(games))
}

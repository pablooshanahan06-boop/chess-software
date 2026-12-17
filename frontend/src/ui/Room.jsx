import { useCallback, useEffect, useRef, useState } from 'react'
import Board from './Board.jsx'
import { ErrorText } from './Lobby.jsx'
import { parseFen } from '../domain/fen.js'
import { describeGame, isFinished, selectSquare } from '../application/useCases.js'
import { rememberGame } from './recentGames.js'

const PROMOTIONS = { QUEEN: 'Dama', ROOK: 'Torre', BISHOP: 'Alfil', KNIGHT: 'Caballo' }
const LETTER = { QUEEN: 'D', ROOK: 'T', BISHOP: 'A', KNIGHT: 'C' }

/** Sala: espera al rival, pinta la partida, envía jugadas y se actualiza con los avisos del backend. */
export default function Room({ useCases, user, room, color, onLeave, onReplay }) {
  const [gameId, setGameId] = useState(room.gameId)
  const [game, setGame] = useState(null)
  const [moves, setMoves] = useState([])
  const [selected, setSelected] = useState(null)
  const [promotion, setPromotion] = useState('QUEEN')
  const [error, setError] = useState(null)
  const [online, setOnline] = useState(true)
  const gameIdRef = useRef(room.gameId)

  const reload = useCallback(async (id) => {
    try {
      const [g, m] = await Promise.all([useCases.loadGame(id), useCases.loadMoves(id)])
      setGame(g)
      setMoves(m)
    } catch (e) {
      setError(e.message)
    }
  }, [useCases])

  // Avisos en tiempo real: el aviso no trae el tablero, solo dice que hay que volver a pedirlo.
  useEffect(() => {
    return useCases.watchRoom(room.id, {
      onChange(id) {
        const current = id ?? gameIdRef.current
        if (!current) return
        gameIdRef.current = current
        setGameId(current)
        reload(current)
      },
      onConnection: setOnline,
    })
  }, [useCases, room.id, reload])

  useEffect(() => {
    if (!gameId) return
    rememberGame(gameId, room.name)
    reload(gameId)
  }, [gameId, room.name, reload])

  async function clickSquare(square) {
    if (!game || isFinished(game)) return
    const board = parseFen(game.fen)
    const result = selectSquare({ board, myColor: color, selected, square, promotion })
    setSelected(result.selected)
    if (!result.move) return
    setError(null)
    try {
      setGame(await useCases.play(user, gameId, result.move))
      setMoves(await useCases.loadMoves(gameId))
    } catch (e) {
      setError(e.message)
    }
  }

  const last = moves.at(-1)

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-semibold">{room.name}</h2>
          <p className="text-sm text-stone-500">
            Código <span className="font-mono font-bold tracking-widest text-stone-800">{room.code}</span>
            {' · '}juegas con {color === 'WHITE' ? 'blancas' : 'negras'}
          </p>
        </div>
        <button onClick={onLeave} className="text-sm text-sky-700 hover:underline">Volver al vestíbulo</button>
      </div>

      {!online && (
        <p className="rounded-lg bg-amber-100 px-3 py-2 text-sm text-amber-900">
          Se ha perdido la conexión con el servidor. Reintentando… La partida está guardada.
        </p>
      )}

      {!game ? (
        <p className="rounded-xl bg-white p-6 text-center shadow">
          Esperando rival… Pásale el código <b className="font-mono">{room.code}</b>.
        </p>
      ) : (
        <div className="flex flex-col gap-6 md:flex-row">
          <div className="flex-1">
            <Board
              board={parseFen(game.fen)}
              orientation={color}
              selected={selected}
              lastMove={last}
              onSquareClick={clickSquare}
            />
          </div>
          <aside className="space-y-3 md:w-56">
            <p className="rounded-lg bg-white p-3 font-medium shadow">{describeGame(game, user)}</p>
            <ErrorText message={error} />
            {isFinished(game) && (
              <button onClick={() => onReplay(gameId)} className="w-full rounded-lg bg-stone-800 py-2 text-white hover:bg-stone-700">
                Ver repetición
              </button>
            )}
            <label className="block text-sm">
              Coronar a{' '}
              <select value={promotion} onChange={(e) => setPromotion(e.target.value)} className="rounded border px-1">
                {Object.entries(PROMOTIONS).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
              </select>
            </label>
            <ol className="max-h-80 overflow-y-auto rounded-lg bg-white p-3 font-mono text-sm shadow">
              {moves.length === 0 && <li className="text-stone-400">Sin jugadas</li>}
              {moves.map((m) => (
                <li key={m.number}>{m.number}. {m.from}-{m.to}{m.promotion ? `=${m.promotion[0]}` : ''}</li>
              ))}
            </ol>
          </aside>
        </div>
      )}
    </div>
  )
}

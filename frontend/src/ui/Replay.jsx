import { useEffect, useState } from 'react'
import Board from './Board.jsx'
import { ErrorText } from './Lobby.jsx'
import { parseFen } from '../domain/fen.js'

const STATUS = { IN_PROGRESS: 'En juego', CHECK: 'Jaque', CHECKMATE: 'Jaque mate', STALEMATE: 'Tablas por ahogado' }

/** Reproductor: avanza y retrocede jugada a jugada por una partida guardada en el backend. */
export default function Replay({ useCases, gameId, onClose }) {
  const [replay, setReplay] = useState(null)
  const [step, setStep] = useState(0)
  const [error, setError] = useState(null)

  useEffect(() => {
    useCases.loadReplay(gameId)
      .then((r) => { setReplay(r); setStep(r.steps.length - 1) })
      .catch((e) => setError(e.message))
  }, [useCases, gameId])

  const last = replay ? replay.steps.length - 1 : 0
  const go = (n) => setStep(Math.max(0, Math.min(last, n)))

  useEffect(() => {
    function onKey(event) {
      if (event.key === 'ArrowLeft') setStep((s) => Math.max(0, s - 1))
      if (event.key === 'ArrowRight') setStep((s) => Math.min(last, s + 1))
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [last])

  const current = replay?.steps[step]

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold">Reproducir partida</h2>
        <button onClick={onClose} className="text-sm text-sky-700 hover:underline">Volver</button>
      </div>
      <ErrorText message={error} />
      {replay && (
        <div className="flex flex-col gap-6 md:flex-row">
          <div className="flex-1 space-y-3">
            <Board board={parseFen(current.fen)} lastMove={current.move} />
            <input
              type="range" min={0} max={last} value={step}
              onChange={(e) => go(Number(e.target.value))}
              className="w-full max-w-md accent-stone-800"
              aria-label="Jugada"
            />
            <div className="flex max-w-md justify-between">
              {[['« Inicio', 0], ['‹ Anterior', step - 1], ['Siguiente ›', step + 1], ['Final »', last]].map(([label, target]) => (
                <button key={label} onClick={() => go(target)}
                  className="rounded-lg bg-white px-3 py-2 text-sm shadow hover:bg-stone-50">{label}</button>
              ))}
            </div>
          </div>
          <aside className="space-y-3 md:w-56">
            <p className="rounded-lg bg-white p-3 shadow">
              <b>{step === 0 ? 'Posición inicial' : `Jugada ${step} de ${last}`}</b>
              {current.move && <span className="block font-mono text-sm">{current.move.from}-{current.move.to}</span>}
            </p>
            <p className="text-sm text-stone-500">
              Estado final: {STATUS[replay.game.status]}. Usa ← y → para moverte.
            </p>
            <ol className="max-h-80 overflow-y-auto rounded-lg bg-white p-3 font-mono text-sm shadow">
              {replay.steps.slice(1).map((s) => (
                <li key={s.ply}>
                  <button onClick={() => go(s.ply)}
                    className={s.ply === step ? 'font-bold text-sky-700' : 'hover:underline'}>
                    {s.ply}. {s.move.from}-{s.move.to}
                  </button>
                </li>
              ))}
            </ol>
          </aside>
        </div>
      )}
    </div>
  )
}

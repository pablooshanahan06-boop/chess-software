import { useEffect, useState } from 'react'
import { loadRecentGames } from './recentGames.js'

/** Vestíbulo: elegir apodo, crear sala, unirse por código o desde la lista de salas abiertas. */
export default function Lobby({ useCases, user, onRegistered, onEnterRoom, onReplay }) {
  if (!user) return <NicknameForm useCases={useCases} onRegistered={onRegistered} />
  return (
    <div className="space-y-6">
      <RoomPicker useCases={useCases} user={user} onEnterRoom={onEnterRoom} />
      <RecordedGames onReplay={onReplay} />
    </div>
  )
}

function RecordedGames({ onReplay }) {
  const [gameId, setGameId] = useState('')
  const recent = loadRecentGames()

  return (
    <section className="rounded-xl bg-white p-5 shadow">
      <h2 className="mb-3 font-semibold">Partidas registradas</h2>
      {recent.length > 0 && (
        <ul className="mb-3 divide-y divide-stone-200">
          {recent.map((g) => (
            <li key={g.gameId} className="flex items-center justify-between py-2">
              <span>{g.roomName} <span className="text-xs text-stone-500">{new Date(g.savedAt).toLocaleString()}</span></span>
              <button onClick={() => onReplay(g.gameId)} className="text-sm text-sky-700 hover:underline">Reproducir</button>
            </li>
          ))}
        </ul>
      )}
      <form onSubmit={(e) => { e.preventDefault(); if (gameId.trim()) onReplay(gameId.trim()) }} className="flex gap-2">
        <input
          value={gameId}
          onChange={(e) => setGameId(e.target.value)}
          className="flex-1 rounded-lg border border-stone-300 px-3 py-2 font-mono text-sm"
          placeholder="Identificador de la partida"
        />
        <button className="rounded-lg border border-stone-800 px-4 py-2 hover:bg-stone-100">Ver</button>
      </form>
    </section>
  )
}

function NicknameForm({ useCases, onRegistered }) {
  const [nickname, setNickname] = useState('')
  const [error, setError] = useState(null)

  async function submit(event) {
    event.preventDefault()
    try {
      onRegistered(await useCases.register(nickname))
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-3 rounded-xl bg-white p-6 shadow">
      <label className="block font-medium" htmlFor="nickname">¿Cómo te llamas?</label>
      <div className="flex gap-2">
        <input
          id="nickname"
          value={nickname}
          onChange={(e) => setNickname(e.target.value)}
          className="flex-1 rounded-lg border border-stone-300 px-3 py-2"
          placeholder="Tu apodo"
          autoFocus
        />
        <button className="rounded-lg bg-stone-800 px-4 py-2 text-white hover:bg-stone-700">Entrar</button>
      </div>
      <ErrorText message={error} />
    </form>
  )
}

function RoomPicker({ useCases, user, onEnterRoom }) {
  const [name, setName] = useState('')
  const [code, setCode] = useState('')
  const [rooms, setRooms] = useState([])
  const [error, setError] = useState(null)

  async function refresh() {
    try {
      setRooms(await useCases.listRooms())
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => {
    refresh()
    const timer = setInterval(refresh, 5000)
    return () => clearInterval(timer)
  }, [])

  async function run(action) {
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e.message)
    }
  }

  const create = (event) => {
    event.preventDefault()
    run(async () => onEnterRoom(await useCases.createRoom(user, name), 'WHITE'))
  }
  const join = (roomCode) => run(async () => onEnterRoom(await useCases.joinRoom(user, roomCode), 'BLACK'))

  const others = rooms.filter((room) => room.host !== user.id)

  return (
    <div className="space-y-6">
      <div className="grid gap-4 sm:grid-cols-2">
        <form onSubmit={create} className="space-y-3 rounded-xl bg-white p-5 shadow">
          <h2 className="font-semibold">Crear sala</h2>
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="w-full rounded-lg border border-stone-300 px-3 py-2"
            placeholder={`Sala de ${user.nickname}`}
          />
          <button className="w-full rounded-lg bg-stone-800 py-2 text-white hover:bg-stone-700">Crear</button>
        </form>

        <form
          onSubmit={(e) => { e.preventDefault(); join(code) }}
          className="space-y-3 rounded-xl bg-white p-5 shadow"
        >
          <h2 className="font-semibold">Unirse con código</h2>
          <input
            value={code}
            onChange={(e) => setCode(e.target.value)}
            className="w-full rounded-lg border border-stone-300 px-3 py-2 uppercase tracking-widest"
            placeholder="ABC123"
            maxLength={6}
          />
          <button className="w-full rounded-lg border border-stone-800 py-2 hover:bg-stone-100">Unirse</button>
        </form>
      </div>

      <ErrorText message={error} />

      <section className="rounded-xl bg-white p-5 shadow">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="font-semibold">Salas esperando rival</h2>
          <button onClick={refresh} className="text-sm text-sky-700 hover:underline">Actualizar</button>
        </div>
        {others.length === 0 ? (
          <p className="text-sm text-stone-500">No hay salas abiertas. Crea una y comparte el código.</p>
        ) : (
          <ul className="divide-y divide-stone-200">
            {others.map((room) => (
              <li key={room.id} className="flex items-center justify-between py-2">
                <span>{room.name} <span className="font-mono text-xs text-stone-500">{room.code}</span></span>
                <button onClick={() => join(room.code)} className="rounded-lg bg-sky-600 px-3 py-1 text-sm text-white hover:bg-sky-500">
                  Jugar
                </button>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}

export function ErrorText({ message }) {
  if (!message) return null
  return <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{message}</p>
}

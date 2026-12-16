import { useMemo, useState } from 'react'
import Lobby from './Lobby.jsx'
import Room from './Room.jsx'
import Replay from './Replay.jsx'
import { createUseCases } from '../application/useCases.js'
import { gameService } from '../composition/app.js'

// Cada pestaña es un jugador: el usuario se guarda en sessionStorage, no en localStorage.
function loadUser() {
  const saved = sessionStorage.getItem('chess-user')
  return saved ? JSON.parse(saved) : null
}

export default function App() {
  const useCases = useMemo(() => createUseCases(gameService), [])
  const [user, setUser] = useState(loadUser)
  const [room, setRoom] = useState(null)
  const [replayId, setReplayId] = useState(null)

  function registered(newUser) {
    sessionStorage.setItem('chess-user', JSON.stringify(newUser))
    setUser(newUser)
  }

  return (
    <main className="mx-auto max-w-3xl p-6">
      <header className="mb-6 flex items-center justify-between">
        <h1 className="text-2xl font-bold">Ajedrez</h1>
        {user && <span className="text-sm text-stone-500">Jugando como <b>{user.nickname}</b></span>}
      </header>
      {replayId ? (
        <Replay useCases={useCases} gameId={replayId} onClose={() => setReplayId(null)} />
      ) : room ? (
        <Room
          useCases={useCases}
          user={user}
          room={room.room}
          color={room.color}
          onLeave={() => setRoom(null)}
          onReplay={(id) => { setRoom(null); setReplayId(id) }}
        />
      ) : (
        <Lobby
          useCases={useCases}
          user={user}
          onRegistered={registered}
          onEnterRoom={(r, color) => setRoom({ room: r, color })}
          onReplay={setReplayId}
        />
      )}
    </main>
  )
}

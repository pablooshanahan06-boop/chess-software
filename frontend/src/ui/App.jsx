import Board from './Board.jsx'
import { parseFen } from '../domain/fen.js'

const INITIAL = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1'

export default function App() {
  return (
    <main className="mx-auto max-w-3xl p-6">
      <h1 className="mb-4 text-2xl font-bold">Ajedrez</h1>
      <Board board={parseFen(INITIAL)} />
    </main>
  )
}

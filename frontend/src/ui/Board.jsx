import { colorOf, squareName, symbolOf } from '../domain/fen.js'

/**
 * Tablero de solo lectura: pinta la posición y avisa de qué casilla se pulsa.
 * No sabe de reglas ni de red; eso lo deciden los casos de uso.
 */
export default function Board({ board, orientation = 'WHITE', selected, lastMove, onSquareClick }) {
  const ranks = orientation === 'WHITE' ? [8, 7, 6, 5, 4, 3, 2, 1] : [1, 2, 3, 4, 5, 6, 7, 8]
  const files = orientation === 'WHITE' ? [0, 1, 2, 3, 4, 5, 6, 7] : [7, 6, 5, 4, 3, 2, 1, 0]

  return (
    <div className="grid aspect-square w-full max-w-md grid-cols-8 overflow-hidden rounded-lg shadow-lg">
      {ranks.map((rank) =>
        files.map((file) => {
          const name = squareName(file, rank)
          const piece = board.rows[8 - rank][file]
          const dark = (file + rank) % 2 === 0
          const highlighted = name === selected || name === lastMove?.from || name === lastMove?.to
          return (
            <button
              key={name}
              type="button"
              title={name}
              onClick={() => onSquareClick?.(name)}
              className={[
                'relative flex items-center justify-center text-4xl leading-none transition-colors',
                dark ? 'bg-amber-700' : 'bg-amber-100',
                highlighted && 'ring-4 ring-inset ring-sky-400',
                colorOf(piece) === 'WHITE' ? 'text-white drop-shadow' : 'text-stone-900',
              ].filter(Boolean).join(' ')}
            >
              {symbolOf(piece)}
              {file === files[0] && (
                <span className="absolute left-0.5 top-0 text-[10px] text-stone-500">{rank}</span>
              )}
            </button>
          )
        }),
      )}
    </div>
  )
}

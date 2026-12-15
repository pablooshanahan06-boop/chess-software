// Lectura de la notación FEN que envía el backend. Sin React ni red: solo datos.

export const FILES = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h']

// Mismo dibujo relleno para los dos colores; el color lo pone la interfaz.
const SYMBOLS = { k: '♚', q: '♛', r: '♜', b: '♝', n: '♞', p: '♟' }
const TEXT_STYLE = '\uFE0E' // evita que el navegador pinte el peón como emoji

/** Devuelve el tablero como 8 filas (de la 8 a la 1) con la letra de la pieza o null, y el turno. */
export function parseFen(fen) {
  const [placement, turn] = fen.trim().split(/\s+/)
  const rows = placement.split('/').map((row) => {
    const squares = []
    for (const ch of row) {
      if (/\d/.test(ch)) squares.push(...Array(Number(ch)).fill(null))
      else squares.push(ch)
    }
    return squares
  })
  if (rows.length !== 8 || rows.some((r) => r.length !== 8)) {
    throw new Error(`FEN no válido: ${fen}`)
  }
  return { rows, turn: turn === 'b' ? 'BLACK' : 'WHITE' }
}

/** Nombre de la casilla, p. ej. (4, 1) -> "e2". fileIndex 0..7, rank 1..8. */
export function squareName(fileIndex, rank) {
  return `${FILES[fileIndex]}${rank}`
}

export function pieceAt(board, square) {
  const fileIndex = FILES.indexOf(square[0])
  const rank = Number(square[1])
  return board.rows[8 - rank][fileIndex]
}

export function colorOf(piece) {
  if (!piece) return null
  return piece === piece.toUpperCase() ? 'WHITE' : 'BLACK'
}

export function symbolOf(piece) {
  return piece ? SYMBOLS[piece.toLowerCase()] + TEXT_STYLE : ''
}

/** Un peón que llega a la última fila corona. */
export function isPromotion(board, from, to) {
  const piece = pieceAt(board, from)
  return (piece === 'P' && to[1] === '8') || (piece === 'p' && to[1] === '1')
}

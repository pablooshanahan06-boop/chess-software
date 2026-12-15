import { describe, expect, it } from 'vitest'
import { colorOf, isPromotion, parseFen, pieceAt } from '../src/domain/fen.js'

const INITIAL = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1'

describe('parseFen', () => {
  it('lee la posición inicial', () => {
    const board = parseFen(INITIAL)
    expect(board.turn).toBe('WHITE')
    expect(pieceAt(board, 'e1')).toBe('K')
    expect(pieceAt(board, 'd8')).toBe('q')
    expect(pieceAt(board, 'e4')).toBeNull()
  })

  it('expande los números en casillas vacías y lee el turno de negras', () => {
    const board = parseFen('rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1')
    expect(board.turn).toBe('BLACK')
    expect(pieceAt(board, 'e4')).toBe('P')
    expect(pieceAt(board, 'e2')).toBeNull()
  })

  it('rechaza un FEN mal formado', () => {
    expect(() => parseFen('8/8/8 w - - 0 1')).toThrow('FEN no válido')
  })

  it('distingue colores y detecta la coronación', () => {
    const board = parseFen('8/4P3/8/8/8/8/8/k6K w - - 0 1')
    expect(colorOf('P')).toBe('WHITE')
    expect(colorOf('k')).toBe('BLACK')
    expect(isPromotion(board, 'e7', 'e8')).toBe(true)
    expect(isPromotion(board, 'h1', 'h2')).toBe(false)
  })
})

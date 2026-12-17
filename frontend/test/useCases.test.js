import { beforeEach, describe, expect, it } from 'vitest'
import { createFakeGameService } from '../src/adapters/fakeGameService.js'
import { createHttpGameService } from '../src/adapters/httpGameService.js'
import { assertGameService } from '../src/application/gameService.js'
import { createUseCases, describeGame, selectSquare } from '../src/application/useCases.js'
import { parseFen } from '../src/domain/fen.js'

const INITIAL = parseFen('rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1')

describe('el puerto GameService', () => {
  it('lo cumplen el adaptador HTTP y el falso', () => {
    expect(() => assertGameService(createHttpGameService())).not.toThrow()
    expect(() => assertGameService(createFakeGameService())).not.toThrow()
  })

  it('rechaza un adaptador incompleto', () => {
    expect(() => assertGameService({ register() {} })).toThrow('falta createRoom')
  })
})

describe('casos de uso con el servicio falso', () => {
  let service
  let useCases

  beforeEach(() => {
    service = createFakeGameService()
    useCases = createUseCases(service)
  })

  it('registra con el apodo sin espacios y valida antes de llamar al servicio', async () => {
    const ana = await useCases.register('  Ana ')
    expect(ana.nickname).toBe('Ana')
    await expect(useCases.register('   ')).rejects.toThrow('Escribe un apodo')
    await expect(useCases.register('x'.repeat(21))).rejects.toThrow('como máximo 20')
    expect(service.calls.filter(([name]) => name === 'register')).toHaveLength(1)
  })

  it('crea una sala con el nombre por defecto si se deja en blanco', async () => {
    const ana = await useCases.register('Ana')
    const room = await useCases.createRoom(ana, '   ')
    expect(room.name).toBe('Sala de Ana')
    expect(await useCases.listRooms()).toHaveLength(1)
  })

  it('normaliza el código al unirse y no llama al servicio si no es válido', async () => {
    const ana = await useCases.register('Ana')
    const luis = await useCases.register('Luis')
    const room = await useCases.createRoom(ana, 'Torneo')
    const joined = await useCases.joinRoom(luis, ` ${room.code.toLowerCase()} `)
    expect(joined.gameId).not.toBeNull()
    await expect(useCases.joinRoom(luis, 'abc')).rejects.toThrow('6 letras o números')
    expect(service.calls.filter(([name]) => name === 'joinRoom')).toHaveLength(1)
  })

  it('envía la jugada con el id del jugador y propaga los errores del servicio', async () => {
    const ana = await useCases.register('Ana')
    const luis = await useCases.register('Luis')
    const { code } = await useCases.createRoom(ana, '')
    const { gameId } = await useCases.joinRoom(luis, code)

    const game = await useCases.play(ana, gameId, { from: 'e2', to: 'e4' })
    expect(game.turn).toBe('BLACK')
    expect(service.calls.at(-1)).toEqual(['playMove', gameId, { player: ana.id, from: 'e2', to: 'e4' }])
    await expect(useCases.play(ana, gameId, { from: 'd2', to: 'd4' })).rejects.toThrow('No es tu turno')
  })

  it('avisa a quien escucha la sala y deja de avisar al darse de baja', async () => {
    const ana = await useCases.register('Ana')
    const luis = await useCases.register('Luis')
    const room = await useCases.createRoom(ana, '')
    const changes = []
    const stop = useCases.watchRoom(room.id, { onChange: (id) => changes.push(id), onConnection() {} })

    const { gameId } = await useCases.joinRoom(luis, room.code)
    await useCases.play(ana, gameId, { from: 'e2', to: 'e4' })
    stop()
    await useCases.play(luis, gameId, { from: 'e7', to: 'e5' })

    expect(changes).toEqual([gameId, gameId])
  })

  it('avisa una sola vez de la desconexión y vuelve a pedir la partida al reconectar', async () => {
    const ana = await useCases.register('Ana')
    const room = await useCases.createRoom(ana, '')
    const connection = []
    const changes = []
    useCases.watchRoom(room.id, { onChange: (id) => changes.push(id), onConnection: (on) => connection.push(on) })

    service.setOnline(room.id, false)
    service.setOnline(room.id, false)   // EventSource repite el error en cada reintento
    service.setOnline(room.id, true)

    expect(connection).toEqual([false, true])
    expect(changes).toEqual([null])
  })
})

describe('selectSquare', () => {
  const click = (square, selected = null, myColor = 'WHITE', board = INITIAL) =>
    selectSquare({ board, myColor, selected, square })

  it('no hace nada si no es tu turno', () => {
    expect(click('e7', null, 'BLACK')).toEqual({ selected: null, move: null })
  })

  it('selecciona solo piezas propias', () => {
    expect(click('e2').selected).toBe('e2')
    expect(click('e7').selected).toBeNull()
    expect(click('e4').selected).toBeNull()
  })

  it('cambia de pieza, deselecciona y mueve', () => {
    expect(click('d2', 'e2').selected).toBe('d2')
    expect(click('e2', 'e2').selected).toBeNull()
    expect(click('e4', 'e2')).toEqual({ selected: null, move: { from: 'e2', to: 'e4' } })
  })

  it('añade la pieza elegida al coronar', () => {
    const board = parseFen('8/4P3/8/8/8/8/8/k6K w - - 0 1')
    const result = selectSquare({ board, myColor: 'WHITE', selected: 'e7', square: 'e8', promotion: 'KNIGHT' })
    expect(result.move).toEqual({ from: 'e7', to: 'e8', promotion: 'KNIGHT' })
  })
})

describe('describeGame', () => {
  const ana = { id: 'a' }
  const game = { white: 'a', black: 'b', turn: 'WHITE', status: 'IN_PROGRESS', winner: null }

  it('dice de quién es el turno y si hay jaque', () => {
    expect(describeGame(game, ana)).toBe('Te toca mover.')
    expect(describeGame({ ...game, turn: 'BLACK', status: 'CHECK' }, ana)).toBe('Jaque. Turno del rival.')
  })

  it('dice quién ha ganado o si son tablas', () => {
    expect(describeGame({ ...game, status: 'CHECKMATE', winner: 'a' }, ana)).toBe('¡Jaque mate! Has ganado.')
    expect(describeGame({ ...game, status: 'CHECKMATE', winner: 'b' }, ana)).toBe('Jaque mate. Has perdido.')
    expect(describeGame({ ...game, status: 'STALEMATE' }, ana)).toBe('Tablas por ahogado.')
  })
})

describe('loadReplay', () => {
  it('une cada posición con la jugada que llevó a ella', async () => {
    const service = createFakeGameService()
    const useCases = createUseCases(service)
    const ana = await useCases.register('Ana')
    const luis = await useCases.register('Luis')
    const { code } = await useCases.createRoom(ana, '')
    const { gameId } = await useCases.joinRoom(luis, code)
    await useCases.play(ana, gameId, { from: 'e2', to: 'e4' })
    await useCases.play(luis, gameId, { from: 'e7', to: 'e5' })

    const { game, steps } = await useCases.loadReplay(` ${gameId} `)
    expect(game.moveCount).toBe(2)
    expect(steps).toHaveLength(3)
    expect(steps[0].move).toBeNull()
    expect(steps[2].move).toMatchObject({ number: 2, from: 'e7', to: 'e5' })
  })

  it('pide el identificador y propaga si la partida no existe', async () => {
    const useCases = createUseCases(createFakeGameService())
    await expect(useCases.loadReplay('  ')).rejects.toThrow('Escribe el identificador')
    await expect(useCases.loadReplay('g999')).rejects.toThrow('No existe la partida g999')
  })
})

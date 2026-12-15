// Raíz de composición del frontend: el único sitio que elige qué adaptador se usa.
import { assertGameService } from '../application/gameService.js'
import { createHttpGameService } from '../adapters/httpGameService.js'

const apiUrl = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export const gameService = assertGameService(createHttpGameService(apiUrl))

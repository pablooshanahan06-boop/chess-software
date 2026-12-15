// Casos de uso de la interfaz. Reciben el puerto GameService y no saben nada de React ni de HTTP.

const CODE_PATTERN = /^[A-Z0-9]{6}$/

export function createUseCases(service) {
  return {
    async register(nickname) {
      const clean = nickname.trim()
      if (clean.length === 0) throw new Error('Escribe un apodo')
      if (clean.length > 20) throw new Error('El apodo tiene como máximo 20 caracteres')
      return service.register(clean)
    },

    createRoom(user, name) {
      return service.createRoom(user.id, name.trim() || undefined)
    },

    listRooms() {
      return service.listRooms()
    },

    async joinRoom(user, code) {
      const clean = code.trim().toUpperCase()
      if (!CODE_PATTERN.test(clean)) throw new Error('El código tiene 6 letras o números')
      return service.joinRoom(user.id, clean)
    },
  }
}

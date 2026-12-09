package es.ulpgc.chess.application.error;

/** Se ha pedido algo que no existe: usuario, sala o partida. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException user(Object id) {
        return new NotFoundException("No existe el usuario " + id);
    }

    public static NotFoundException room(Object codeOrId) {
        return new NotFoundException("No existe la sala " + codeOrId);
    }

    public static NotFoundException game(Object id) {
        return new NotFoundException("No existe la partida " + id);
    }
}

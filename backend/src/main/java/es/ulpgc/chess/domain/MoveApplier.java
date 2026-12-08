package es.ulpgc.chess.domain;

/**
 * Sabe cómo cambia la posición al aplicar un movimiento.
 * Está separado de Position para que cada clase tenga una sola responsabilidad.
 */
final class MoveApplier {

    private MoveApplier() {
    }

    static Position apply(Position position, Move move) {
        Board next = position.board().move(move.from(), move.to());
        return new Position(next, position.turn().opposite());
    }
}

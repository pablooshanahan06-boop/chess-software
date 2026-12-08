package es.ulpgc.chess.domain;

import java.util.Objects;

/**
 * Todo lo que hace falta saber para seguir la partida: el tablero y a quién le toca.
 * Es inmutable: aplicar un movimiento devuelve una posición nueva.
 */
public record Position(Board board, Color turn) {

    public Position {
        Objects.requireNonNull(board, "La posición necesita un tablero");
        Objects.requireNonNull(turn, "La posición necesita un turno");
    }

    public static Position initial() {
        return new Position(Board.initial(), Color.WHITE);
    }

    /** Aplica el movimiento sin comprobar si es legal: eso lo hace LegalMoves. */
    public Position apply(Move move) {
        return MoveApplier.apply(this, move);
    }
}

package es.ulpgc.chess.domain;

import java.util.Objects;

/**
 * Todo lo que hace falta saber para seguir la partida: el tablero, a quién le toca
 * y qué enroques siguen permitidos. Es inmutable: aplicar un movimiento devuelve una posición nueva.
 */
public record Position(Board board, Color turn, CastlingRights castling) {

    public Position {
        Objects.requireNonNull(board, "La posición necesita un tablero");
        Objects.requireNonNull(turn, "La posición necesita un turno");
        Objects.requireNonNull(castling, "La posición necesita sus derechos de enroque");
    }

    /** Posición sin enroques permitidos: útil para montar tableros de prueba. */
    public Position(Board board, Color turn) {
        this(board, turn, CastlingRights.none());
    }

    public static Position initial() {
        return new Position(Board.initial(), Color.WHITE, CastlingRights.all());
    }

    /** Aplica el movimiento sin comprobar si es legal: eso lo hace LegalMoves. */
    public Position apply(Move move) {
        return MoveApplier.apply(this, move);
    }
}

package es.ulpgc.chess.domain;

import java.util.Objects;
import java.util.Optional;

/**
 * Todo lo que hace falta saber para seguir la partida: el tablero, a quién le toca,
 * qué enroques siguen permitidos y, si el último movimiento fue un avance doble de peón,
 * la casilla donde se puede capturar al paso (enPassant; null si no hay).
 * Es inmutable: aplicar un movimiento devuelve una posición nueva.
 */
public record Position(Board board, Color turn, CastlingRights castling, Square enPassant) {

    public Position {
        Objects.requireNonNull(board, "La posición necesita un tablero");
        Objects.requireNonNull(turn, "La posición necesita un turno");
        Objects.requireNonNull(castling, "La posición necesita sus derechos de enroque");
    }

    public Position(Board board, Color turn, CastlingRights castling) {
        this(board, turn, castling, null);
    }

    /** Posición sin enroques ni captura al paso: útil para montar tableros de prueba. */
    public Position(Board board, Color turn) {
        this(board, turn, CastlingRights.none(), null);
    }

    public static Position initial() {
        return new Position(Board.initial(), Color.WHITE, CastlingRights.all(), null);
    }

    public Optional<Square> enPassantTarget() {
        return Optional.ofNullable(enPassant);
    }

    /** Aplica el movimiento sin comprobar si es legal: eso lo hace LegalMoves. */
    public Position apply(Move move) {
        return MoveApplier.apply(this, move);
    }
}

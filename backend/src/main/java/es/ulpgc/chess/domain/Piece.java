package es.ulpgc.chess.domain;

import java.util.Objects;

/** Una pieza concreta: su color y su tipo. Es inmutable. */
public record Piece(Color color, PieceType type) {

    public Piece {
        Objects.requireNonNull(color, "La pieza necesita un color");
        Objects.requireNonNull(type, "La pieza necesita un tipo");
    }

    public static Piece of(Color color, PieceType type) {
        return new Piece(color, type);
    }
}

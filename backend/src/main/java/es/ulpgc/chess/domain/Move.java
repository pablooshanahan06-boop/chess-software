package es.ulpgc.chess.domain;

import java.util.Objects;

/** Un movimiento: de qué casilla sale la pieza y a cuál llega. */
public record Move(Square from, Square to) {

    public Move {
        Objects.requireNonNull(from, "El movimiento necesita casilla de origen");
        Objects.requireNonNull(to, "El movimiento necesita casilla de destino");
        if (from.equals(to)) {
            throw new IllegalArgumentException("Origen y destino no pueden ser la misma casilla");
        }
    }

    public static Move of(Square from, Square to) {
        return new Move(from, to);
    }

    public static Move of(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }

    @Override
    public String toString() {
        return from.name() + to.name();
    }
}

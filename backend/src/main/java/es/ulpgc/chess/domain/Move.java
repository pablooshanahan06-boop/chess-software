package es.ulpgc.chess.domain;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Un movimiento: de qué casilla sale la pieza y a cuál llega.
 * promotion solo se usa cuando un peón llega a la última fila (null en el resto).
 */
public record Move(Square from, Square to, PieceType promotion) {

    private static final Set<PieceType> PROMOTABLE =
            EnumSet.of(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);

    public Move {
        Objects.requireNonNull(from, "El movimiento necesita casilla de origen");
        Objects.requireNonNull(to, "El movimiento necesita casilla de destino");
        if (from.equals(to)) {
            throw new IllegalArgumentException("Origen y destino no pueden ser la misma casilla");
        }
        if (promotion != null && !PROMOTABLE.contains(promotion)) {
            throw new IllegalArgumentException("Un peón no puede convertirse en " + promotion);
        }
    }

    public Move(Square from, Square to) {
        this(from, to, null);
    }

    public static Move of(Square from, Square to) {
        return new Move(from, to);
    }

    public static Move of(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }

    public static Move promoting(Square from, Square to, PieceType promotion) {
        return new Move(from, to, promotion);
    }

    public static Move promoting(String from, String to, PieceType promotion) {
        return new Move(Square.of(from), Square.of(to), promotion);
    }

    public static Set<PieceType> promotionChoices() {
        return PROMOTABLE;
    }

    public boolean isPromotion() {
        return promotion != null;
    }

    @Override
    public String toString() {
        return from.name() + to.name() + (isPromotion() ? "=" + promotion : "");
    }
}

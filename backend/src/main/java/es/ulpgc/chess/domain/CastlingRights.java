package es.ulpgc.chess.domain;

/**
 * Qué enroques siguen permitidos. Se pierden para siempre cuando se mueve el rey,
 * o cuando la torre de ese lado se mueve o es capturada.
 */
public record CastlingRights(boolean whiteKingSide, boolean whiteQueenSide,
                             boolean blackKingSide, boolean blackQueenSide) {

    public static CastlingRights all() {
        return new CastlingRights(true, true, true, true);
    }

    public static CastlingRights none() {
        return new CastlingRights(false, false, false, false);
    }

    public boolean kingSide(Color color) {
        return color == Color.WHITE ? whiteKingSide : blackKingSide;
    }

    public boolean queenSide(Color color) {
        return color == Color.WHITE ? whiteQueenSide : blackQueenSide;
    }

    /** Derechos que quedan después del movimiento: basta con que toque e1, h1, a1, e8, h8 o a8. */
    public CastlingRights after(Move move) {
        return new CastlingRights(
                whiteKingSide && !touches(move, "e1") && !touches(move, "h1"),
                whiteQueenSide && !touches(move, "e1") && !touches(move, "a1"),
                blackKingSide && !touches(move, "e8") && !touches(move, "h8"),
                blackQueenSide && !touches(move, "e8") && !touches(move, "a8"));
    }

    private static boolean touches(Move move, String square) {
        Square s = Square.of(square);
        return move.from().equals(s) || move.to().equals(s);
    }
}

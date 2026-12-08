package es.ulpgc.chess.domain;

/**
 * Sabe cómo cambia la posición al aplicar un movimiento.
 * Está separado de Position para que cada clase tenga una sola responsabilidad.
 */
final class MoveApplier {

    private MoveApplier() {
    }

    static Position apply(Position position, Move move) {
        Piece piece = position.board().at(move.from()).orElseThrow(
                () -> new IllegalArgumentException("No hay ninguna pieza en " + move.from()));
        Board next = position.board().move(move.from(), move.to());
        if (isCastling(piece, move)) {
            next = moveCastlingRook(next, move);
        }
        return new Position(next, position.turn().opposite(), position.castling().after(move));
    }

    /** El enroque se reconoce porque el rey avanza dos columnas. */
    private static boolean isCastling(Piece piece, Move move) {
        return piece.type() == PieceType.KING && Math.abs(move.to().file() - move.from().file()) == 2;
    }

    private static Board moveCastlingRook(Board board, Move move) {
        int rank = move.from().rank();
        boolean kingSide = move.to().file() > move.from().file();
        Square rookFrom = new Square(kingSide ? 7 : 0, rank);
        Square rookTo = new Square(kingSide ? 5 : 3, rank);
        return board.move(rookFrom, rookTo);
    }
}

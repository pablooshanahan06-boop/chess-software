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
        if (isEnPassantCapture(position, piece, move)) {
            // El peón capturado no está en la casilla de destino, sino detrás de ella.
            next = next.remove(new Square(move.to().file(), move.from().rank()));
        }
        if (move.isPromotion()) {
            next = next.place(move.to(), Piece.of(piece.color(), move.promotion()));
        }
        return new Position(next, position.turn().opposite(),
                position.castling().after(move), newEnPassantTarget(piece, move));
    }

    private static boolean isEnPassantCapture(Position position, Piece piece, Move move) {
        return piece.type() == PieceType.PAWN
                && move.to().equals(position.enPassant())
                && move.to().file() != move.from().file();
    }

    /** Tras un avance doble de peón, la casilla que ha saltado queda disponible para capturar al paso. */
    private static Square newEnPassantTarget(Piece piece, Move move) {
        if (piece.type() == PieceType.PAWN && Math.abs(move.to().rank() - move.from().rank()) == 2) {
            return new Square(move.from().file(), (move.from().rank() + move.to().rank()) / 2);
        }
        return null;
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

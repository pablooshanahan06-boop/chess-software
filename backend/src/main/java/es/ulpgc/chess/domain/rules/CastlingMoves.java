package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Los enroques posibles del rey que está en from. Se comprueban todas las condiciones:
 * el derecho sigue vigente, la torre está en su casilla, el camino está libre
 * y el rey no está en jaque ni pasa por una casilla atacada.
 */
public final class CastlingMoves {

    private final CheckDetector checks;

    public CastlingMoves(CheckDetector checks) {
        this.checks = checks;
    }

    public List<Move> from(Position position, Square from) {
        Color color = position.turn();
        int rank = color == Color.WHITE ? 0 : 7;
        Board board = position.board();
        if (!from.equals(new Square(4, rank)) || checks.isInCheck(board, color)) {
            return List.of();
        }

        List<Move> moves = new ArrayList<>();
        if (position.castling().kingSide(color)
                && hasOwnRook(board, new Square(7, rank), color)
                && emptyAndSafe(board, color, rank, 5, 6)) {
            moves.add(Move.of(from, new Square(6, rank)));
        }
        if (position.castling().queenSide(color)
                && hasOwnRook(board, new Square(0, rank), color)
                && board.isEmpty(new Square(1, rank))
                && emptyAndSafe(board, color, rank, 3, 2)) {
            moves.add(Move.of(from, new Square(2, rank)));
        }
        return moves;
    }

    private static boolean hasOwnRook(Board board, Square square, Color color) {
        return board.at(square).equals(Optional.of(Piece.of(color, PieceType.ROOK)));
    }

    /** Las casillas por las que pasa el rey tienen que estar vacías y sin atacar. */
    private boolean emptyAndSafe(Board board, Color color, int rank, int... files) {
        for (int file : files) {
            Square square = new Square(file, rank);
            if (!board.isEmpty(square) || checks.isAttacked(board, square, color.opposite())) {
                return false;
            }
        }
        return true;
    }
}

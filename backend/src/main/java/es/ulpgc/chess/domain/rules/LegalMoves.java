package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.Square;
import es.ulpgc.chess.domain.movement.MovementRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Los movimientos legales de una posición: los que permite cada pieza (MovementRules)
 * quitando los que dejarían al rey propio en jaque.
 */
public final class LegalMoves {

    private final MovementRules rules;
    private final CheckDetector checks;
    private final CastlingMoves castling;

    public LegalMoves(MovementRules rules, CheckDetector checks) {
        this.rules = rules;
        this.checks = checks;
        this.castling = new CastlingMoves(checks);
    }

    public CheckDetector checks() {
        return checks;
    }

    public static LegalMoves standard() {
        MovementRules rules = MovementRules.standard();
        return new LegalMoves(rules, new CheckDetector(rules));
    }

    public List<Move> of(Position position) {
        return position.board().squaresOf(position.turn()).stream()
                .flatMap(from -> candidates(position, from).stream())
                .filter(move -> !leavesKingInCheck(position, move))
                .toList();
    }

    public List<Move> from(Position position, Square from) {
        return of(position).stream()
                .filter(move -> move.from().equals(from))
                .toList();
    }

    public boolean isLegal(Position position, Move move) {
        return of(position).contains(move);
    }

    private List<Move> candidates(Position position, Square from) {
        List<Move> moves = new ArrayList<>();
        PieceType type = position.board().at(from).orElseThrow().type();
        for (Square to : rules.targets(position.board(), from)) {
            if (type == PieceType.PAWN && isLastRank(to, position.turn())) {
                // Al llegar a la última fila el peón tiene que convertirse: una jugada por cada pieza posible.
                for (PieceType choice : Move.promotionChoices()) {
                    moves.add(Move.promoting(from, to, choice));
                }
            } else {
                moves.add(Move.of(from, to));
            }
        }
        if (type == PieceType.KING) {
            moves.addAll(castling.from(position, from));
        }
        if (type == PieceType.PAWN) {
            enPassant(position, from).ifPresent(moves::add);
        }
        return moves;
    }

    private static boolean isLastRank(Square square, Color color) {
        return square.rank() == (color == Color.WHITE ? 7 : 0);
    }

    /** El peón puede capturar al paso si la casilla objetivo está en diagonal hacia delante. */
    private Optional<Move> enPassant(Position position, Square from) {
        int forward = position.turn() == Color.WHITE ? 1 : -1;
        return position.enPassantTarget()
                .filter(target -> target.rank() == from.rank() + forward)
                .filter(target -> Math.abs(target.file() - from.file()) == 1)
                .map(target -> Move.of(from, target));
    }

    private boolean leavesKingInCheck(Position position, Move move) {
        return checks.isInCheck(position.apply(move).board(), position.turn());
    }
}

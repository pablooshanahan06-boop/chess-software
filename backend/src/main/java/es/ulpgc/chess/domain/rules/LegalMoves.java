package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.Square;
import es.ulpgc.chess.domain.movement.MovementRules;

import java.util.List;

/**
 * Los movimientos legales de una posición: los que permite cada pieza (MovementRules)
 * quitando los que dejarían al rey propio en jaque.
 */
public final class LegalMoves {

    private final MovementRules rules;
    private final CheckDetector checks;

    public LegalMoves(MovementRules rules, CheckDetector checks) {
        this.rules = rules;
        this.checks = checks;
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
        return rules.targets(position.board(), from).stream()
                .map(to -> Move.of(from, to))
                .toList();
    }

    private boolean leavesKingInCheck(Position position, Move move) {
        return checks.isInCheck(position.apply(move).board(), position.turn());
    }
}

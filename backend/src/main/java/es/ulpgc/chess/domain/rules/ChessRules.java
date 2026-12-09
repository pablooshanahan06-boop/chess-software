package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.movement.MovementRules;

import java.util.List;

/** Punto de entrada único a las reglas: qué movimientos son legales y cómo queda la partida. */
public final class ChessRules {

    private final LegalMoves legal;
    private final GameStatusResolver status;

    public ChessRules(LegalMoves legal, GameStatusResolver status) {
        this.legal = legal;
        this.status = status;
    }

    public static ChessRules standard() {
        MovementRules movement = MovementRules.standard();
        CheckDetector checks = new CheckDetector(movement);
        LegalMoves legal = new LegalMoves(movement, checks);
        return new ChessRules(legal, new GameStatusResolver(legal, checks));
    }

    public boolean isLegal(Position position, Move move) {
        return legal.isLegal(position, move);
    }

    public List<Move> legalMoves(Position position) {
        return legal.of(position);
    }

    public GameStatus statusOf(Position position) {
        return status.statusOf(position);
    }
}

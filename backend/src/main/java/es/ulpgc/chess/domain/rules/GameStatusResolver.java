package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.Position;

/**
 * Decide el estado de la partida para el jugador al que le toca:
 * sin movimientos legales es mate si está en jaque y ahogado si no lo está.
 */
public final class GameStatusResolver {

    private final LegalMoves legal;
    private final CheckDetector checks;

    public GameStatusResolver(LegalMoves legal, CheckDetector checks) {
        this.legal = legal;
        this.checks = checks;
    }

    public GameStatus statusOf(Position position) {
        boolean inCheck = checks.isInCheck(position.board(), position.turn());
        boolean canMove = !legal.of(position).isEmpty();
        if (canMove) {
            return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }
        return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
    }
}

package es.ulpgc.chess.domain.rules;

/** Cómo está la partida después de un movimiento. */
public enum GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE;

    public boolean isFinished() {
        return this == CHECKMATE || this == STALEMATE;
    }
}

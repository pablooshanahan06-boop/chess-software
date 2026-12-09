package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.user.UserId;

import java.time.Instant;
import java.util.Objects;

/** Una jugada ya hecha, tal como se guarda en el registro de la partida. number empieza en 1. */
public record MoveRecord(GameId gameId, int number, UserId player, Move move, Instant playedAt) {

    public MoveRecord {
        Objects.requireNonNull(gameId);
        Objects.requireNonNull(player);
        Objects.requireNonNull(move);
        Objects.requireNonNull(playedAt);
        if (number < 1) {
            throw new IllegalArgumentException("El número de jugada empieza en 1");
        }
    }
}

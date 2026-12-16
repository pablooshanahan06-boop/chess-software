package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.application.replay.PositionTimeline;
import es.ulpgc.chess.domain.game.GameId;

public interface GetTimeline {
    PositionTimeline of(GameId id);
}

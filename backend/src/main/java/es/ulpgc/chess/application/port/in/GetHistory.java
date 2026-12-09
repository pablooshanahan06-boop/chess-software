package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;

import java.util.List;

public interface GetHistory {
    List<MoveRecord> of(GameId id);
}

package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;

public interface GetGame {
    Game get(GameId id);
}

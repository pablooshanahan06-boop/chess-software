package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.application.command.PlayMoveCommand;
import es.ulpgc.chess.domain.game.Game;

public interface PlayMove {
    Game play(PlayMoveCommand command);
}

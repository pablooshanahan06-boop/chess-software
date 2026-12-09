package es.ulpgc.chess.application.command;

import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.user.UserId;

public record PlayMoveCommand(GameId gameId, UserId player, Move move) {
}

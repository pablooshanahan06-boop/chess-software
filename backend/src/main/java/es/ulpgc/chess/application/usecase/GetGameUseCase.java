package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.application.port.in.GetGame;
import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;

public final class GetGameUseCase implements GetGame {

    private final GameRepository games;

    public GetGameUseCase(GameRepository games) {
        this.games = games;
    }

    @Override
    public Game get(GameId id) {
        return games.find(id).orElseThrow(() -> NotFoundException.game(id));
    }
}

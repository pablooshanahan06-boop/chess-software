package es.ulpgc.chess.application.port.out;

import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;

import java.util.List;
import java.util.Optional;

public interface GameRepository {
    void save(Game game);

    Optional<Game> find(GameId id);

    List<Game> findAll();
}

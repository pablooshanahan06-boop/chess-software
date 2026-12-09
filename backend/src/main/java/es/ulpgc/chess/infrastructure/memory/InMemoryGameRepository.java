package es.ulpgc.chess.infrastructure.memory;

import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryGameRepository implements GameRepository {

    private final Map<GameId, Game> games = new ConcurrentHashMap<>();

    @Override
    public void save(Game game) {
        games.put(game.id(), game);
    }

    @Override
    public Optional<Game> find(GameId id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public List<Game> findAll() {
        return List.copyOf(games.values());
    }
}

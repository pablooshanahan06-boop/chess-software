package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.domain.Fen;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.room.RoomId;
import es.ulpgc.chess.domain.rules.GameStatus;
import es.ulpgc.chess.domain.user.UserId;

import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Guarda cada estado de la partida con la posición en FEN. La última línea de cada partida es la actual. */
public final class JsonlGameRepository implements GameRepository {

    private final JsonlFile file;
    private final Map<GameId, Game> games = new ConcurrentHashMap<>();

    public JsonlGameRepository(Path dataDir) {
        this.file = new JsonlFile(dataDir, "games.jsonl");
        for (Map<String, String> r : file.readAll()) {
            Game game = new Game(
                    new GameId(r.get("id")),
                    new RoomId(r.get("room")),
                    new UserId(r.get("white")),
                    new UserId(r.get("black")),
                    Fen.read(r.get("fen")),
                    GameStatus.valueOf(r.get("status")),
                    Integer.parseInt(r.get("moves")),
                    Instant.parse(r.get("startedAt")));
            games.put(game.id(), game);
        }
    }

    @Override
    public void save(Game game) {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("id", game.id().value());
        r.put("room", game.roomId().value());
        r.put("white", game.white().value());
        r.put("black", game.black().value());
        r.put("fen", Fen.write(game.position()));
        r.put("status", game.status().name());
        r.put("moves", String.valueOf(game.moveCount()));
        r.put("startedAt", game.startedAt().toString());
        file.append(r);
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

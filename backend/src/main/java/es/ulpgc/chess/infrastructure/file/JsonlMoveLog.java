package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.application.port.out.MoveLog;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Square;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;
import es.ulpgc.chess.domain.user.UserId;

import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Histórico de jugadas en moves.jsonl: aquí sí cada línea es una jugada distinta. */
public final class JsonlMoveLog implements MoveLog {

    private final JsonlFile file;
    private final Map<GameId, List<MoveRecord>> moves = new ConcurrentHashMap<>();

    public JsonlMoveLog(Path dataDir) {
        this.file = new JsonlFile(dataDir, "moves.jsonl");
        for (Map<String, String> r : file.readAll()) {
            Square from = Square.of(r.get("from"));
            Square to = Square.of(r.get("to"));
            Move move = r.get("promotion") == null
                    ? Move.of(from, to)
                    : Move.promoting(from, to, PieceType.valueOf(r.get("promotion")));
            remember(new MoveRecord(new GameId(r.get("game")), Integer.parseInt(r.get("number")),
                    new UserId(r.get("player")), move, Instant.parse(r.get("playedAt"))));
        }
    }

    @Override
    public void append(MoveRecord record) {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("game", record.gameId().value());
        r.put("number", String.valueOf(record.number()));
        r.put("player", record.player().value());
        r.put("from", record.move().from().name());
        r.put("to", record.move().to().name());
        r.put("promotion", record.move().isPromotion() ? record.move().promotion().name() : null);
        r.put("playedAt", record.playedAt().toString());
        file.append(r);
        remember(record);
    }

    @Override
    public List<MoveRecord> of(GameId gameId) {
        return List.copyOf(moves.getOrDefault(gameId, List.of()));
    }

    private void remember(MoveRecord record) {
        moves.computeIfAbsent(record.gameId(), id -> new CopyOnWriteArrayList<>()).add(record);
    }
}

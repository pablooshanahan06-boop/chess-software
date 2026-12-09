package es.ulpgc.chess.infrastructure.memory;

import es.ulpgc.chess.application.port.out.MoveLog;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryMoveLog implements MoveLog {

    private final Map<GameId, List<MoveRecord>> moves = new ConcurrentHashMap<>();

    @Override
    public void append(MoveRecord move) {
        moves.computeIfAbsent(move.gameId(), id -> new CopyOnWriteArrayList<>()).add(move);
    }

    @Override
    public List<MoveRecord> of(GameId gameId) {
        return List.copyOf(moves.getOrDefault(gameId, List.of()));
    }
}

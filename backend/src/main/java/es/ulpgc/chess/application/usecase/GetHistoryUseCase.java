package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.application.port.in.GetHistory;
import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.application.port.out.MoveLog;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;

import java.util.Comparator;
import java.util.List;

/** Las jugadas de una partida en el orden en que se hicieron. */
public final class GetHistoryUseCase implements GetHistory {

    private final GameRepository games;
    private final MoveLog log;

    public GetHistoryUseCase(GameRepository games, MoveLog log) {
        this.games = games;
        this.log = log;
    }

    @Override
    public List<MoveRecord> of(GameId id) {
        if (games.find(id).isEmpty()) throw NotFoundException.game(id);
        return log.of(id).stream()
                .sorted(Comparator.comparingInt(MoveRecord::number))
                .toList();
    }
}

package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.port.in.GetHistory;
import es.ulpgc.chess.application.port.in.GetTimeline;
import es.ulpgc.chess.application.replay.PositionTimeline;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;

/** Línea temporal de una partida para reproducirla: se construye a partir del historial de jugadas. */
public final class GetTimelineUseCase implements GetTimeline {

    private final GetHistory history;

    public GetTimelineUseCase(GetHistory history) {
        this.history = history;
    }

    @Override
    public PositionTimeline of(GameId id) {
        return new PositionTimeline(history.of(id).stream().map(MoveRecord::move).toList());
    }
}

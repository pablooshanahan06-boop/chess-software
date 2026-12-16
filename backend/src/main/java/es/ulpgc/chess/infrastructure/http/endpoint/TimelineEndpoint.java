package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.port.in.GetTimeline;
import es.ulpgc.chess.domain.Fen;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** GET /games/{id}/timeline  → la posición (FEN) tras cada jugada, empezando por la inicial */
public final class TimelineEndpoint implements Endpoint {

    private final GetTimeline getTimeline;

    public TimelineEndpoint(GetTimeline getTimeline) {
        this.getTimeline = getTimeline;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        List<Map<String, Object>> steps = new ArrayList<>();
        int ply = 0;
        for (Position position : getTimeline.of(new GameId(input.pathParam("id")))) {
            Map<String, Object> step = new LinkedHashMap<>();
            step.put("ply", ply++);
            step.put("fen", Fen.write(position));
            steps.add(step);
        }
        return HttpReply.ok(steps);
    }
}

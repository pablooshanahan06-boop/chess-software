package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.port.in.GetHistory;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

/** GET /games/{id}/moves  → jugadas en orden */
public final class HistoryEndpoint implements Endpoint {

    private final GetHistory getHistory;

    public HistoryEndpoint(GetHistory getHistory) {
        this.getHistory = getHistory;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        return HttpReply.ok(getHistory.of(new GameId(input.pathParam("id"))).stream().map(Views::move).toList());
    }
}

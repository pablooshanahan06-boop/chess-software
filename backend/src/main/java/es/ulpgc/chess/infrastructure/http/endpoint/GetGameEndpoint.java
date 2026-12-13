package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.port.in.GetGame;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

/** GET /games/{id}  → estado de la partida con el tablero en FEN */
public final class GetGameEndpoint implements Endpoint {

    private final GetGame getGame;

    public GetGameEndpoint(GetGame getGame) {
        this.getGame = getGame;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        return HttpReply.ok(Views.game(getGame.get(new GameId(input.pathParam("id")))));
    }
}

package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.command.PlayMoveCommand;
import es.ulpgc.chess.application.port.in.PlayMove;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Square;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.user.UserId;
import es.ulpgc.chess.infrastructure.http.BadRequestException;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

import java.util.Map;

/** POST /games/{id}/moves  {"player": "<id>", "from": "e2", "to": "e4", "promotion": "QUEEN" (opcional)} */
public final class PlayMoveEndpoint implements Endpoint {

    private final PlayMove playMove;

    public PlayMoveEndpoint(PlayMove playMove) {
        this.playMove = playMove;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        Map<String, String> json = input.json();
        Square from = Square.of(HttpInput.required(json, "from"));
        Square to = Square.of(HttpInput.required(json, "to"));
        String promotion = json.get("promotion");
        Move move = promotion == null || promotion.isBlank()
                ? Move.of(from, to)
                : Move.promoting(from, to, pieceType(promotion));

        var command = new PlayMoveCommand(new GameId(input.pathParam("id")),
                new UserId(HttpInput.required(json, "player")), move);
        return HttpReply.ok(Views.game(playMove.play(command)));
    }

    private static PieceType pieceType(String name) {
        try {
            return PieceType.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Pieza de promoción desconocida: " + name);
        }
    }
}

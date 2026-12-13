package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.command.JoinRoomCommand;
import es.ulpgc.chess.application.port.in.JoinRoom;
import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.user.UserId;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

import java.util.Map;

/** POST /rooms/join  {"guest": "<id de usuario>", "code": "K7P2QX"} */
public final class JoinRoomEndpoint implements Endpoint {

    private final JoinRoom joinRoom;

    public JoinRoomEndpoint(JoinRoom joinRoom) {
        this.joinRoom = joinRoom;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        Map<String, String> json = input.json();
        var command = new JoinRoomCommand(new UserId(HttpInput.required(json, "guest")),
                RoomCode.of(HttpInput.required(json, "code")));
        return HttpReply.ok(Views.room(joinRoom.join(command)));
    }
}

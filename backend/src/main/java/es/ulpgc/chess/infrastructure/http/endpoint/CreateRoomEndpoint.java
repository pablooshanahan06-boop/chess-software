package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.command.CreateRoomCommand;
import es.ulpgc.chess.application.port.in.CreateRoom;
import es.ulpgc.chess.domain.user.UserId;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

import java.util.Map;

/** POST /rooms  {"host": "<id de usuario>", "name": "opcional"} */
public final class CreateRoomEndpoint implements Endpoint {

    private final CreateRoom createRoom;

    public CreateRoomEndpoint(CreateRoom createRoom) {
        this.createRoom = createRoom;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        Map<String, String> json = input.json();
        var command = new CreateRoomCommand(new UserId(HttpInput.required(json, "host")), json.get("name"));
        return HttpReply.created(Views.room(createRoom.create(command)));
    }
}

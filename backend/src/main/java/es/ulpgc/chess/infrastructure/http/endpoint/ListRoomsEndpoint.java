package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.port.in.ListOpenRooms;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

/** GET /rooms  → salas que esperan rival */
public final class ListRoomsEndpoint implements Endpoint {

    private final ListOpenRooms listOpenRooms;

    public ListRoomsEndpoint(ListOpenRooms listOpenRooms) {
        this.listOpenRooms = listOpenRooms;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        return HttpReply.ok(listOpenRooms.list().stream().map(Views::room).toList());
    }
}

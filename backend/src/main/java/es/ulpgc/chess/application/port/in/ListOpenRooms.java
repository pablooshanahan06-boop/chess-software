package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.domain.room.Room;

import java.util.List;

public interface ListOpenRooms {
    List<Room> list();
}

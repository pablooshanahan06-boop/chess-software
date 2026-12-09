package es.ulpgc.chess.application.port.out;

import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.room.RoomId;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);

    Optional<Room> find(RoomId id);

    Optional<Room> findByCode(RoomCode code);

    List<Room> findAll();
}

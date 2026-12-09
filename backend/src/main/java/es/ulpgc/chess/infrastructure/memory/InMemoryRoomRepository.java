package es.ulpgc.chess.infrastructure.memory;

import es.ulpgc.chess.application.port.out.RoomRepository;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.room.RoomId;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryRoomRepository implements RoomRepository {

    private final Map<RoomId, Room> rooms = new ConcurrentHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.id(), room);
    }

    @Override
    public Optional<Room> find(RoomId id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public Optional<Room> findByCode(RoomCode code) {
        return rooms.values().stream().filter(r -> r.code().equals(code)).findFirst();
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(rooms.values());
    }
}

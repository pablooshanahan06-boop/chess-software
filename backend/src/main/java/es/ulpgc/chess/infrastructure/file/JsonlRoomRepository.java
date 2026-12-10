package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.application.port.out.RoomRepository;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.room.RoomId;
import es.ulpgc.chess.domain.user.UserId;

import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class JsonlRoomRepository implements RoomRepository {

    private final JsonlFile file;
    private final Map<RoomId, Room> rooms = new ConcurrentHashMap<>();

    public JsonlRoomRepository(Path dataDir) {
        this.file = new JsonlFile(dataDir, "rooms.jsonl");
        for (Map<String, String> r : file.readAll()) {
            Room room = new Room(
                    new RoomId(r.get("id")),
                    new RoomCode(r.get("code")),
                    r.get("name"),
                    new UserId(r.get("host")),
                    r.get("guest") == null ? null : new UserId(r.get("guest")),
                    r.get("game") == null ? null : new GameId(r.get("game")),
                    Instant.parse(r.get("createdAt")));
            rooms.put(room.id(), room);
        }
    }

    @Override
    public void save(Room room) {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("id", room.id().value());
        r.put("code", room.code().value());
        r.put("name", room.name());
        r.put("host", room.host().value());
        r.put("guest", room.guestId().map(UserId::value).orElse(null));
        r.put("game", room.game().map(GameId::value).orElse(null));
        r.put("createdAt", room.createdAt().toString());
        file.append(r);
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

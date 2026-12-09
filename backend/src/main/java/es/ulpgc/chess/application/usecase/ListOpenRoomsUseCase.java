package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.port.in.ListOpenRooms;
import es.ulpgc.chess.application.port.out.RoomRepository;
import es.ulpgc.chess.domain.room.Room;

import java.util.Comparator;
import java.util.List;

/** Las salas que esperan rival, de la más nueva a la más antigua. */
public final class ListOpenRoomsUseCase implements ListOpenRooms {

    private final RoomRepository rooms;

    public ListOpenRoomsUseCase(RoomRepository rooms) {
        this.rooms = rooms;
    }

    @Override
    public List<Room> list() {
        return rooms.findAll().stream()
                .filter(Room::isWaiting)
                .sorted(Comparator.comparing(Room::createdAt).reversed())
                .toList();
    }
}

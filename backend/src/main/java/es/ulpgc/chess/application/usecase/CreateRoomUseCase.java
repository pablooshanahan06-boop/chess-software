package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.command.CreateRoomCommand;
import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.application.port.in.CreateRoom;
import es.ulpgc.chess.application.port.out.IdGenerator;
import es.ulpgc.chess.application.port.out.RoomCodeGenerator;
import es.ulpgc.chess.application.port.out.RoomRepository;
import es.ulpgc.chess.application.port.out.UserRepository;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.room.RoomId;
import es.ulpgc.chess.domain.user.User;

import java.time.Clock;

public final class CreateRoomUseCase implements CreateRoom {

    private final RoomRepository rooms;
    private final UserRepository users;
    private final IdGenerator ids;
    private final RoomCodeGenerator codes;
    private final Clock clock;

    public CreateRoomUseCase(RoomRepository rooms, UserRepository users, IdGenerator ids,
                             RoomCodeGenerator codes, Clock clock) {
        this.rooms = rooms;
        this.users = users;
        this.ids = ids;
        this.codes = codes;
        this.clock = clock;
    }

    @Override
    public Room create(CreateRoomCommand command) {
        User host = users.find(command.host()).orElseThrow(() -> NotFoundException.user(command.host()));
        String name = command.name() == null || command.name().isBlank()
                ? "Sala de " + host.nickname()
                : command.name();
        Room room = Room.create(new RoomId(ids.next()), freeCode(), name, host.id(), clock.instant());
        rooms.save(room);
        return room;
    }

    /** Pide códigos hasta encontrar uno que no use otra sala. */
    private RoomCode freeCode() {
        RoomCode code = codes.next();
        while (rooms.findByCode(code).isPresent()) {
            code = codes.next();
        }
        return code;
    }
}

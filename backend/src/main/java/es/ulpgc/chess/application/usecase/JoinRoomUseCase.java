package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.event.GameEvent;
import es.ulpgc.chess.application.command.JoinRoomCommand;
import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.application.port.in.JoinRoom;
import es.ulpgc.chess.application.port.out.EventPublisher;
import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.application.port.out.IdGenerator;
import es.ulpgc.chess.application.port.out.RoomRepository;
import es.ulpgc.chess.application.port.out.UserRepository;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.user.User;

import java.time.Clock;

/** El invitado entra con el código y empieza la partida: el anfitrión lleva blancas. */
public final class JoinRoomUseCase implements JoinRoom {

    private final RoomRepository rooms;
    private final UserRepository users;
    private final GameRepository games;
    private final IdGenerator ids;
    private final Clock clock;
    private final EventPublisher events;

    public JoinRoomUseCase(RoomRepository rooms, UserRepository users, GameRepository games,
                           IdGenerator ids, Clock clock, EventPublisher events) {
        this.rooms = rooms;
        this.users = users;
        this.games = games;
        this.ids = ids;
        this.clock = clock;
        this.events = events;
    }

    @Override
    public synchronized Room join(JoinRoomCommand command) {
        Room room = rooms.findByCode(command.code()).orElseThrow(() -> NotFoundException.room(command.code()));
        User guest = users.find(command.guest()).orElseThrow(() -> NotFoundException.user(command.guest()));

        GameId gameId = new GameId(ids.next());
        Room joined = room.join(guest.id(), gameId);   // aquí se comprueba que la sala no esté llena
        games.save(Game.start(gameId, room.id(), room.host(), guest.id(), clock.instant()));
        rooms.save(joined);
        events.publish(GameEvent.playerJoined(joined.id(), gameId));
        return joined;
    }
}

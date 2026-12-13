package es.ulpgc.chess.application;

import es.ulpgc.chess.application.command.CreateRoomCommand;
import es.ulpgc.chess.application.command.JoinRoomCommand;
import es.ulpgc.chess.application.command.PlayMoveCommand;
import es.ulpgc.chess.application.event.GameEvent;
import es.ulpgc.chess.application.port.out.EventPublisher;
import es.ulpgc.chess.application.usecase.CreateRoomUseCase;
import es.ulpgc.chess.application.usecase.JoinRoomUseCase;
import es.ulpgc.chess.application.usecase.PlayMoveUseCase;
import es.ulpgc.chess.application.usecase.RegisterUserUseCase;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.NotYourTurnException;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.rules.ChessRules;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.infrastructure.memory.InMemoryGameRepository;
import es.ulpgc.chess.infrastructure.memory.InMemoryMoveLog;
import es.ulpgc.chess.infrastructure.memory.InMemoryRoomRepository;
import es.ulpgc.chess.infrastructure.memory.InMemoryUserRepository;
import es.ulpgc.chess.infrastructure.memory.RandomRoomCodeGenerator;
import es.ulpgc.chess.infrastructure.memory.UuidIdGenerator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventsTest {

    @Test
    void joining_and_moving_publish_one_event_each_and_errors_publish_nothing() {
        List<GameEvent> published = new ArrayList<>();
        EventPublisher recorder = published::add;   // doble de prueba: apunta lo que se publica

        var users = new InMemoryUserRepository();
        var rooms = new InMemoryRoomRepository();
        var games = new InMemoryGameRepository();
        var ids = new UuidIdGenerator();
        Clock clock = Clock.systemUTC();

        User ana = new RegisterUserUseCase(users, ids).register("Ana");
        User luis = new RegisterUserUseCase(users, ids).register("Luis");
        Room room = new CreateRoomUseCase(rooms, users, ids, new RandomRoomCodeGenerator(), clock)
                .create(new CreateRoomCommand(ana.id(), null));
        assertTrue(published.isEmpty(), "crear una sala no avisa a nadie: todavía no hay rival");

        GameId game = new JoinRoomUseCase(rooms, users, games, ids, clock, recorder)
                .join(new JoinRoomCommand(luis.id(), room.code())).game().orElseThrow();
        var play = new PlayMoveUseCase(games, new InMemoryMoveLog(), ChessRules.standard(), clock, recorder);
        play.play(new PlayMoveCommand(game, ana.id(), Move.of("e2", "e4")));
        assertThrows(NotYourTurnException.class,
                () -> play.play(new PlayMoveCommand(game, ana.id(), Move.of("d2", "d4"))));

        assertEquals(List.of(
                GameEvent.playerJoined(room.id(), game),
                GameEvent.movePlayed(room.id(), game, 1)), published);
    }
}

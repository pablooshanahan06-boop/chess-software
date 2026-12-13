package es.ulpgc.chess.application;

import es.ulpgc.chess.application.port.out.EventPublisher;
import es.ulpgc.chess.application.command.CreateRoomCommand;
import es.ulpgc.chess.application.command.JoinRoomCommand;
import es.ulpgc.chess.application.command.PlayMoveCommand;
import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.application.port.out.IdGenerator;
import es.ulpgc.chess.application.port.out.RoomCodeGenerator;
import es.ulpgc.chess.application.usecase.*;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.Square;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.IllegalMoveException;
import es.ulpgc.chess.domain.game.MoveRecord;
import es.ulpgc.chess.domain.game.NotYourTurnException;
import es.ulpgc.chess.domain.room.CannotJoinOwnRoomException;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.rules.ChessRules;
import es.ulpgc.chess.domain.rules.GameStatus;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;
import es.ulpgc.chess.infrastructure.memory.InMemoryGameRepository;
import es.ulpgc.chess.infrastructure.memory.InMemoryMoveLog;
import es.ulpgc.chess.infrastructure.memory.InMemoryRoomRepository;
import es.ulpgc.chess.infrastructure.memory.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Flujo completo de la capa de aplicación sin red ni disco:
 * repositorios en memoria y dobles de prueba hechos con clases anónimas.
 */
class GameFlowTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-09T18:00:00Z"), ZoneOffset.UTC);

    private RegisterUserUseCase register;
    private CreateRoomUseCase createRoom;
    private JoinRoomUseCase joinRoom;
    private ListOpenRoomsUseCase openRooms;
    private PlayMoveUseCase playMove;
    private GetGameUseCase getGame;
    private GetHistoryUseCase history;

    @BeforeEach
    void wire() {
        var users = new InMemoryUserRepository();
        var rooms = new InMemoryRoomRepository();
        var games = new InMemoryGameRepository();
        var log = new InMemoryMoveLog();

        // Clase anónima: ids predecibles para poder leer los fallos del test.
        IdGenerator ids = new IdGenerator() {
            private int counter = 0;

            @Override
            public String next() {
                return "id-" + (++counter);
            }
        };
        // El primer código choca a propósito con el segundo: obliga a reintentar.
        RoomCodeGenerator codes = new RoomCodeGenerator() {
            private final Iterator<String> values = List.of("AAAAAA", "AAAAAA", "BBBBBB", "CCCCCC").iterator();

            @Override
            public RoomCode next() {
                return new RoomCode(values.next());
            }
        };

        register = new RegisterUserUseCase(users, ids);
        createRoom = new CreateRoomUseCase(rooms, users, ids, codes, clock);
        joinRoom = new JoinRoomUseCase(rooms, users, games, ids, clock, EventPublisher.NONE);
        openRooms = new ListOpenRoomsUseCase(rooms);
        playMove = new PlayMoveUseCase(games, log, ChessRules.standard(), clock, EventPublisher.NONE);
        getGame = new GetGameUseCase(games);
        history = new GetHistoryUseCase(games, log);
    }

    private static Move move(String from, String to) {
        return Move.of(Square.of(from), Square.of(to));
    }

    @Test
    void two_players_meet_by_code_and_play() {
        User ana = register.register("Ana");
        User luis = register.register("Luis");

        Room room = createRoom.create(new CreateRoomCommand(ana.id(), ""));
        assertEquals("Sala de Ana", room.name());
        assertEquals(List.of(room), openRooms.list());

        Room joined = joinRoom.join(new JoinRoomCommand(luis.id(), room.code()));
        assertTrue(openRooms.list().isEmpty());
        GameId gameId = joined.game().orElseThrow();

        playMove.play(new PlayMoveCommand(gameId, ana.id(), move("e2", "e4")));
        playMove.play(new PlayMoveCommand(gameId, luis.id(), move("e7", "e5")));
        Game game = playMove.play(new PlayMoveCommand(gameId, ana.id(), move("g1", "f3")));

        assertEquals(3, game.moveCount());
        assertEquals(luis.id(), getGame.get(gameId).playerToMove());
        assertEquals(GameStatus.IN_PROGRESS, game.status());

        List<MoveRecord> moves = history.of(gameId);
        assertEquals(List.of(1, 2, 3), moves.stream().map(MoveRecord::number).toList());
        assertEquals(move("e7", "e5"), moves.get(1).move());
        assertEquals(luis.id(), moves.get(1).player());
    }

    @Test
    void a_repeated_room_code_is_retried() {
        User ana = register.register("Ana");
        User luis = register.register("Luis");
        Room first = createRoom.create(new CreateRoomCommand(ana.id(), "Primera"));
        Room second = createRoom.create(new CreateRoomCommand(luis.id(), "Segunda"));
        assertEquals("AAAAAA", first.code().value());
        assertEquals("BBBBBB", second.code().value());
    }

    @Test
    void errors_reach_the_caller() {
        User ana = register.register("Ana");
        User luis = register.register("Luis");
        Room room = createRoom.create(new CreateRoomCommand(ana.id(), "Partida"));

        assertThrows(NotFoundException.class,
                () -> joinRoom.join(new JoinRoomCommand(luis.id(), new RoomCode("ZZZZZZ"))));
        assertThrows(NotFoundException.class,
                () -> createRoom.create(new CreateRoomCommand(new UserId("nadie"), "x")));
        assertThrows(CannotJoinOwnRoomException.class,
                () -> joinRoom.join(new JoinRoomCommand(ana.id(), room.code())));

        GameId gameId = joinRoom.join(new JoinRoomCommand(luis.id(), room.code())).game().orElseThrow();
        assertThrows(NotYourTurnException.class,
                () -> playMove.play(new PlayMoveCommand(gameId, luis.id(), move("e7", "e5"))));
        assertThrows(IllegalMoveException.class,
                () -> playMove.play(new PlayMoveCommand(gameId, ana.id(), move("e2", "e5"))));
        assertThrows(NotFoundException.class, () -> getGame.get(new GameId("no-existe")));
        assertTrue(history.of(gameId).isEmpty(), "una jugada rechazada no se apunta");
    }
}

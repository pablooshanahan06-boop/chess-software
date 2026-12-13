package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.application.port.out.EventPublisher;
import es.ulpgc.chess.application.command.CreateRoomCommand;
import es.ulpgc.chess.application.command.JoinRoomCommand;
import es.ulpgc.chess.application.command.PlayMoveCommand;
import es.ulpgc.chess.application.usecase.CreateRoomUseCase;
import es.ulpgc.chess.application.usecase.JoinRoomUseCase;
import es.ulpgc.chess.application.usecase.PlayMoveUseCase;
import es.ulpgc.chess.application.usecase.RegisterUserUseCase;
import es.ulpgc.chess.domain.Fen;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.rules.ChessRules;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;
import es.ulpgc.chess.infrastructure.memory.RandomRoomCodeGenerator;
import es.ulpgc.chess.infrastructure.memory.UuidIdGenerator;
import es.ulpgc.chess.infrastructure.json.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceTest {

    @TempDir
    Path dataDir;

    @Test
    void the_game_survives_a_restart() {
        var users = new JsonlUserRepository(dataDir);
        var rooms = new JsonlRoomRepository(dataDir);
        var games = new JsonlGameRepository(dataDir);
        var log = new JsonlMoveLog(dataDir);
        var ids = new UuidIdGenerator();
        Clock clock = Clock.systemUTC();

        var register = new RegisterUserUseCase(users, ids);
        User ana = register.register("Ana");
        User luis = register.register("Luis");
        Room room = new CreateRoomUseCase(rooms, users, ids, new RandomRoomCodeGenerator(), clock)
                .create(new CreateRoomCommand(ana.id(), "Revancha \"final\""));
        GameId gameId = new JoinRoomUseCase(rooms, users, games, ids, clock, EventPublisher.NONE)
                .join(new JoinRoomCommand(luis.id(), room.code())).game().orElseThrow();
        var play = new PlayMoveUseCase(games, log, ChessRules.standard(), clock, EventPublisher.NONE);
        play.play(new PlayMoveCommand(gameId, ana.id(), Move.of("e2", "e4")));
        play.play(new PlayMoveCommand(gameId, luis.id(), Move.of("e7", "e5")));
        Game before = play.play(new PlayMoveCommand(gameId, ana.id(), Move.of("g1", "f3")));

        // "Reinicio": objetos nuevos que solo tienen los ficheros
        var users2 = new JsonlUserRepository(dataDir);
        var rooms2 = new JsonlRoomRepository(dataDir);
        var games2 = new JsonlGameRepository(dataDir);
        var log2 = new JsonlMoveLog(dataDir);

        Game after = games2.find(gameId).orElseThrow();
        assertEquals(before, after);
        assertEquals(luis.id(), after.playerToMove());
        assertEquals(List.of(1, 2, 3), log2.of(gameId).stream().map(MoveRecord::number).toList());
        assertEquals("Luis", users2.find(luis.id()).orElseThrow().nickname());

        Room savedRoom = rooms2.findByCode(room.code()).orElseThrow();
        assertFalse(savedRoom.isWaiting());
        assertEquals("Revancha \"final\"", savedRoom.name());

        // Y se puede seguir jugando donde se quedó
        Game next = new PlayMoveUseCase(games2, log2, ChessRules.standard(), clock, EventPublisher.NONE)
                .play(new PlayMoveCommand(gameId, luis.id(), Move.of("b8", "c6")));
        assertEquals(4, next.moveCount());
    }

    @Test
    void a_promotion_is_stored_with_its_piece() {
        var log = new JsonlMoveLog(dataDir);
        GameId game = new GameId("g1");
        log.append(new MoveRecord(game, 1, new UserId("u1"),
                Move.promoting("a7", "a8", PieceType.KNIGHT), Instant.parse("2026-12-10T10:00:00Z")));

        Move stored = new JsonlMoveLog(dataDir).of(game).get(0).move();
        assertEquals(PieceType.KNIGHT, stored.promotion());
    }

    @Test
    void fen_of_the_initial_position_is_the_standard_one() {
        String fen = Fen.write(Position.initial());
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -", fen);
        assertEquals(Position.initial(), Fen.read(fen));
    }

    @Test
    void json_lines_keep_quotes_accents_and_nulls() {
        var original = new java.util.LinkedHashMap<String, String>();
        original.put("name", "Sala de \"Peón\" \\ niño\nfin");
        original.put("guest", null);
        String line = Json.write(original);

        assertFalse(line.contains("\n"), "un registro nunca ocupa más de una línea");
        assertEquals(original, Json.readObject(line));
        assertEquals(Map.of(), Json.readObject("{}"));
        assertThrows(IllegalArgumentException.class, () -> Json.readObject("{\"a\":"));
    }
}

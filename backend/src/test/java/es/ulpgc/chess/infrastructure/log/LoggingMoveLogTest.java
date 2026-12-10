package es.ulpgc.chess.infrastructure.log;

import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;
import es.ulpgc.chess.domain.user.UserId;
import es.ulpgc.chess.infrastructure.memory.InMemoryMoveLog;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class LoggingMoveLogTest {

    @Test
    void writes_a_trace_and_delegates() {
        var inner = new InMemoryMoveLog();
        var buffer = new ByteArrayOutputStream();
        var log = new LoggingMoveLog(inner, new PrintStream(buffer, true, StandardCharsets.UTF_8));
        GameId game = new GameId("g1");

        log.append(new MoveRecord(game, 1, new UserId("ana"), Move.of("e2", "e4"), Instant.EPOCH));

        assertEquals(1, inner.of(game).size(), "el log de dentro recibe la jugada");
        assertEquals(inner.of(game), log.of(game));
        String trace = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(trace.contains("[movimiento]") && trace.contains("e2") && trace.contains("ana"), trace);
    }
}

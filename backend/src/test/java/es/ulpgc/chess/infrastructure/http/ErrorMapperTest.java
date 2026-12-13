package es.ulpgc.chess.infrastructure.http;

import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.game.GameFinishedException;
import es.ulpgc.chess.domain.game.IllegalMoveException;
import es.ulpgc.chess.domain.game.NotAPlayerException;
import es.ulpgc.chess.domain.game.NotYourTurnException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorMapperTest {

    private final ErrorMapper mapper = new ErrorMapper();

    @Test
    void each_error_gets_its_status() {
        assertEquals(404, mapper.statusOf(NotFoundException.game("x")));
        assertEquals(404, mapper.statusOf(new RouteNotFoundException("GET", "/nada")));
        assertEquals(403, mapper.statusOf(new NotAPlayerException()));
        assertEquals(409, mapper.statusOf(new IllegalMoveException(Move.of("e2", "e5"))));
        assertEquals(409, mapper.statusOf(new NotYourTurnException()));
        assertEquals(409, mapper.statusOf(new GameFinishedException()));
        assertEquals(400, mapper.statusOf(new BadRequestException("falta algo")));
        assertEquals(400, mapper.statusOf(new IllegalArgumentException("casilla z9")));
        assertEquals(500, mapper.statusOf(new IllegalStateException("bug")));
    }

    @Test
    void unexpected_errors_do_not_leak_details() {
        HttpReply reply = mapper.toReply(new IllegalStateException("prueba: fallo interno simulado"));
        assertEquals(new HttpReply(500, Map.of("error", "Error interno del servidor")), reply);
    }
}

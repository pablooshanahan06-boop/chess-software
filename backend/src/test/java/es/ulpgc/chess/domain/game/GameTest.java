package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.room.RoomId;
import es.ulpgc.chess.domain.rules.ChessRules;
import es.ulpgc.chess.domain.rules.GameStatus;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private final ChessRules rules = ChessRules.standard();
    private final UserId white = new UserId("blancas");
    private final UserId black = new UserId("negras");

    private Game newGame() {
        return Game.start(new GameId("g1"), new RoomId("r1"), white, black, Instant.EPOCH);
    }

    @Test
    void empiezan_las_blancas() {
        Game game = newGame();
        assertEquals(white, game.playerToMove());
        assertEquals(Color.WHITE, game.colorOf(white).orElseThrow());
        assertEquals(Color.BLACK, game.colorOf(black).orElseThrow());
    }

    @Test
    void jugar_cambia_el_turno_y_cuenta_la_jugada() {
        Game after = newGame().play(white, Move.of("e2", "e4"), rules);
        assertEquals(black, after.playerToMove());
        assertEquals(1, after.moveCount());
    }

    @Test
    void no_se_puede_mover_fuera_de_turno() {
        assertThrows(NotYourTurnException.class, () -> newGame().play(black, Move.of("e7", "e5"), rules));
    }

    @Test
    void quien_no_juega_no_puede_mover() {
        assertThrows(NotAPlayerException.class,
                () -> newGame().play(new UserId("espectador"), Move.of("e2", "e4"), rules));
    }

    @Test
    void un_movimiento_ilegal_se_rechaza() {
        assertThrows(IllegalMoveException.class, () -> newGame().play(white, Move.of("e2", "e5"), rules));
    }

    @Test
    void tras_el_mate_hay_ganador_y_no_se_puede_seguir() {
        Game game = newGame()
                .play(white, Move.of("f2", "f3"), rules)
                .play(black, Move.of("e7", "e5"), rules)
                .play(white, Move.of("g2", "g4"), rules)
                .play(black, Move.of("d8", "h4"), rules);

        assertEquals(GameStatus.CHECKMATE, game.status());
        assertEquals(black, game.winner().orElseThrow());
        assertThrows(GameFinishedException.class, () -> game.play(white, Move.of("a2", "a3"), rules));
    }

    @Test
    void el_apodo_se_limpia_y_tiene_longitud_minima() {
        assertEquals("Ana", new User(new UserId("u1"), "  Ana ").nickname());
        assertThrows(IllegalArgumentException.class, () -> new User(new UserId("u2"), "A"));
    }
}

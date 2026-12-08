package es.ulpgc.chess.domain;

import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.PAWN;
import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void la_partida_empieza_con_las_blancas() {
        assertEquals(WHITE, Position.initial().turn());
    }

    @Test
    void aplicar_un_movimiento_mueve_la_pieza_y_cambia_el_turno() {
        Position after = Position.initial().apply(Move.of("e2", "e4"));

        assertEquals(BLACK, after.turn());
        assertEquals(Piece.of(WHITE, PAWN), after.board().at(Square.of("e4")).orElseThrow());
        assertTrue(after.board().isEmpty(Square.of("e2")));
    }

    @Test
    void la_posicion_original_no_cambia() {
        Position start = Position.initial();
        start.apply(Move.of("e2", "e4"));
        assertEquals(WHITE, start.turn());
        assertTrue(start.board().isEmpty(Square.of("e4")));
    }

    @Test
    void un_movimiento_no_puede_empezar_y_acabar_en_la_misma_casilla() {
        assertThrows(IllegalArgumentException.class, () -> Move.of("e2", "e2"));
    }
}

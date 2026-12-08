package es.ulpgc.chess.domain;

import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void la_posicion_inicial_tiene_32_piezas_16_de_cada_color() {
        Board board = Board.initial();
        assertEquals(32, board.count());
        assertEquals(16, board.squaresOf(WHITE).size());
        assertEquals(16, board.squaresOf(BLACK).size());
    }

    @Test
    void los_reyes_y_las_damas_empiezan_en_su_sitio() {
        Board board = Board.initial();
        assertEquals(Piece.of(WHITE, KING), board.at(Square.of("e1")).orElseThrow());
        assertEquals(Piece.of(WHITE, QUEEN), board.at(Square.of("d1")).orElseThrow());
        assertEquals(Piece.of(BLACK, KING), board.at(Square.of("e8")).orElseThrow());
        assertEquals(Piece.of(BLACK, PAWN), board.at(Square.of("a7")).orElseThrow());
    }

    @Test
    void el_centro_empieza_vacio() {
        assertTrue(Board.initial().isEmpty(Square.of("e4")));
    }

    @Test
    void mover_devuelve_un_tablero_nuevo_y_no_cambia_el_original() {
        Board before = Board.initial();
        Board after = before.move(Square.of("e2"), Square.of("e4"));

        assertTrue(after.isEmpty(Square.of("e2")));
        assertEquals(Piece.of(WHITE, PAWN), after.at(Square.of("e4")).orElseThrow());

        assertEquals(Piece.of(WHITE, PAWN), before.at(Square.of("e2")).orElseThrow());
        assertTrue(before.isEmpty(Square.of("e4")));
    }

    @Test
    void mover_a_una_casilla_ocupada_captura_la_pieza() {
        Board board = Board.empty()
                .place(Square.of("d4"), Piece.of(WHITE, ROOK))
                .place(Square.of("d7"), Piece.of(BLACK, PAWN));

        Board after = board.move(Square.of("d4"), Square.of("d7"));

        assertEquals(1, after.count());
        assertEquals(Piece.of(WHITE, ROOK), after.at(Square.of("d7")).orElseThrow());
    }

    @Test
    void no_se_puede_mover_desde_una_casilla_vacia() {
        assertThrows(IllegalArgumentException.class,
                () -> Board.initial().move(Square.of("e4"), Square.of("e5")));
    }

    @Test
    void el_mapa_de_piezas_no_se_puede_modificar_desde_fuera() {
        Board board = Board.initial();
        assertThrows(UnsupportedOperationException.class,
                () -> board.pieces().put(Square.of("e4"), Piece.of(WHITE, QUEEN)));
    }
}

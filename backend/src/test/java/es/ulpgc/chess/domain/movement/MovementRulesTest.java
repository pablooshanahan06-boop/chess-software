package es.ulpgc.chess.domain.movement;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.Piece;
import es.ulpgc.chess.domain.Square;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

class MovementRulesTest {

    private final MovementRules rules = MovementRules.standard();

    /** Destinos como conjunto de nombres ("e4", "f5"...), para comparar sin importar el orden. */
    private Set<String> targets(Board board, String from) {
        return rules.targets(board, Square.of(from)).stream()
                .map(Square::name)
                .collect(Collectors.toSet());
    }

    private static Board with(String square, Piece piece) {
        return Board.empty().place(Square.of(square), piece);
    }

    @Test
    void la_torre_en_un_tablero_vacio_llega_a_14_casillas() {
        Board board = with("d4", Piece.of(WHITE, ROOK));
        assertEquals(14, targets(board, "d4").size());
    }

    @Test
    void el_alfil_en_el_centro_llega_a_13_casillas() {
        Board board = with("d4", Piece.of(WHITE, BISHOP));
        assertEquals(13, targets(board, "d4").size());
    }

    @Test
    void la_dama_en_el_centro_llega_a_27_casillas() {
        Board board = with("d4", Piece.of(WHITE, QUEEN));
        assertEquals(27, targets(board, "d4").size());
    }

    @Test
    void la_torre_se_para_antes_de_una_pieza_propia_y_captura_una_rival() {
        Board board = with("a1", Piece.of(WHITE, ROOK))
                .place(Square.of("a4"), Piece.of(WHITE, PAWN))
                .place(Square.of("d1"), Piece.of(BLACK, KNIGHT));

        assertEquals(Set.of("a2", "a3", "b1", "c1", "d1"), targets(board, "a1"));
    }

    @Test
    void en_la_posicion_inicial_torres_alfiles_y_damas_no_se_pueden_mover() {
        Board board = Board.initial();
        for (String square : List.of("a1", "c1", "d1", "f1", "h1")) {
            assertTrue(targets(board, square).isEmpty(), "Debería estar bloqueada: " + square);
        }
    }

    @Test
    void el_caballo_salta_por_encima_de_las_piezas() {
        assertEquals(Set.of("a3", "c3"), targets(Board.initial(), "b1"));
    }

    @Test
    void el_caballo_en_una_esquina_solo_tiene_dos_saltos() {
        Board board = with("a1", Piece.of(WHITE, KNIGHT));
        assertEquals(Set.of("b3", "c2"), targets(board, "a1"));
    }

    @Test
    void el_rey_en_el_centro_tiene_8_casillas() {
        Board board = with("e4", Piece.of(WHITE, KING));
        assertEquals(8, targets(board, "e4").size());
    }

    @Test
    void el_rey_no_puede_ir_a_una_casilla_con_pieza_propia() {
        Board board = with("e1", Piece.of(WHITE, KING))
                .place(Square.of("e2"), Piece.of(WHITE, PAWN));
        assertFalse(targets(board, "e1").contains("e2"));
    }

    @Test
    void el_peon_blanco_avanza_una_o_dos_desde_su_fila_de_salida() {
        assertEquals(Set.of("e3", "e4"), targets(Board.initial(), "e2"));
    }

    @Test
    void el_peon_negro_avanza_hacia_abajo() {
        assertEquals(Set.of("d6", "d5"), targets(Board.initial(), "d7"));
    }

    @Test
    void fuera_de_su_fila_de_salida_el_peon_solo_avanza_una() {
        Board board = with("e3", Piece.of(WHITE, PAWN));
        assertEquals(Set.of("e4"), targets(board, "e3"));
    }

    @Test
    void el_peon_no_avanza_si_tiene_una_pieza_delante() {
        Board board = with("e2", Piece.of(WHITE, PAWN))
                .place(Square.of("e3"), Piece.of(BLACK, PAWN));
        assertTrue(targets(board, "e2").isEmpty());
    }

    @Test
    void el_peon_captura_en_diagonal_solo_piezas_rivales() {
        Board board = with("e4", Piece.of(WHITE, PAWN))
                .place(Square.of("d5"), Piece.of(BLACK, PAWN))
                .place(Square.of("f5"), Piece.of(WHITE, KNIGHT));

        assertEquals(Set.of("e5", "d5"), targets(board, "e4"));
    }

    @Test
    void una_casilla_vacia_no_tiene_destinos() {
        assertTrue(targets(Board.initial(), "e4").isEmpty());
    }
}

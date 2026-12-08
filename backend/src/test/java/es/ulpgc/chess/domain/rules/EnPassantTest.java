package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.*;
import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.PAWN;
import static org.junit.jupiter.api.Assertions.*;

class EnPassantTest {

    private final LegalMoves legal = LegalMoves.standard();

    /** 1. e4 a6 2. e5 d5: el peón negro acaba de saltar d7-d5 al lado del peón blanco de e5. */
    private static Position afterBlackDoubleStep() {
        return Position.initial()
                .apply(Move.of("e2", "e4"))
                .apply(Move.of("a7", "a6"))
                .apply(Move.of("e4", "e5"))
                .apply(Move.of("d7", "d5"));
    }

    @Test
    void un_avance_doble_deja_marcada_la_casilla_saltada() {
        assertEquals(Square.of("d6"), afterBlackDoubleStep().enPassantTarget().orElseThrow());
    }

    @Test
    void un_avance_simple_no_deja_casilla_de_captura_al_paso() {
        Position position = Position.initial().apply(Move.of("e2", "e3"));
        assertTrue(position.enPassantTarget().isEmpty());
    }

    @Test
    void se_puede_capturar_al_paso_justo_despues_del_avance_doble() {
        assertTrue(legal.isLegal(afterBlackDoubleStep(), Move.of("e5", "d6")));
    }

    @Test
    void la_captura_al_paso_quita_el_peon_que_salto() {
        Position after = afterBlackDoubleStep().apply(Move.of("e5", "d6"));
        assertEquals(Piece.of(WHITE, PAWN), after.board().at(Square.of("d6")).orElseThrow());
        assertTrue(after.board().isEmpty(Square.of("d5")));
        assertTrue(after.board().isEmpty(Square.of("e5")));
    }

    @Test
    void si_no_se_captura_enseguida_se_pierde_el_derecho() {
        Position later = afterBlackDoubleStep()
                .apply(Move.of("h2", "h3"))
                .apply(Move.of("h7", "h6"));
        assertFalse(legal.isLegal(later, Move.of("e5", "d6")));
    }

    @Test
    void el_peon_negro_tambien_captura_al_paso() {
        Position position = Position.initial()
                .apply(Move.of("a2", "a3"))
                .apply(Move.of("d7", "d5"))
                .apply(Move.of("a3", "a4"))
                .apply(Move.of("d5", "d4"))
                .apply(Move.of("e2", "e4"));
        assertEquals(BLACK, position.turn());
        assertTrue(legal.isLegal(position, Move.of("d4", "e3")));
    }
}

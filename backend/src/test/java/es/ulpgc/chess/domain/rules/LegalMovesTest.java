package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.*;
import es.ulpgc.chess.domain.movement.MovementRules;
import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

class LegalMovesTest {

    private final LegalMoves legal = LegalMoves.standard();

    @Test
    void en_la_posicion_inicial_hay_20_movimientos_legales() {
        assertEquals(20, legal.of(Position.initial()).size());
    }

    @Test
    void una_pieza_clavada_no_puede_dejar_al_rey_en_jaque() {
        // El alfil blanco de e2 tapa el jaque de la torre negra de e8.
        Board board = Board.empty()
                .place(Square.of("e1"), Piece.of(WHITE, KING))
                .place(Square.of("e2"), Piece.of(WHITE, BISHOP))
                .place(Square.of("e8"), Piece.of(BLACK, ROOK))
                .place(Square.of("a8"), Piece.of(BLACK, KING));

        assertTrue(legal.from(new Position(board, WHITE), Square.of("e2")).isEmpty());
    }

    @Test
    void el_rey_no_puede_meterse_en_una_casilla_atacada() {
        Board board = Board.empty()
                .place(Square.of("e1"), Piece.of(WHITE, KING))
                .place(Square.of("d8"), Piece.of(BLACK, ROOK))
                .place(Square.of("a8"), Piece.of(BLACK, KING));

        assertFalse(legal.isLegal(new Position(board, WHITE), Move.of("e1", "d1")));
        assertTrue(legal.isLegal(new Position(board, WHITE), Move.of("e1", "f1")));
    }

    @Test
    void estando_en_jaque_solo_valen_los_movimientos_que_lo_resuelven() {
        // Jaque de la torre en e8: el rey se aparta o la torre blanca de a2 se interpone en e2.
        Board board = Board.empty()
                .place(Square.of("e1"), Piece.of(WHITE, KING))
                .place(Square.of("a2"), Piece.of(WHITE, ROOK))
                .place(Square.of("e8"), Piece.of(BLACK, ROOK))
                .place(Square.of("a8"), Piece.of(BLACK, KING));
        Position position = new Position(board, WHITE);

        assertTrue(legal.isLegal(position, Move.of("a2", "e2")));
        assertFalse(legal.isLegal(position, Move.of("a2", "a3")));
    }

    @Test
    void detecta_el_jaque_de_un_peon() {
        CheckDetector checks = new CheckDetector(MovementRules.standard());
        Board board = Board.empty()
                .place(Square.of("e4"), Piece.of(WHITE, KING))
                .place(Square.of("d5"), Piece.of(BLACK, PAWN));
        assertTrue(checks.isInCheck(board, WHITE));
    }

    @Test
    void un_peon_no_da_jaque_hacia_delante() {
        CheckDetector checks = new CheckDetector(MovementRules.standard());
        Board board = Board.empty()
                .place(Square.of("e4"), Piece.of(WHITE, KING))
                .place(Square.of("e5"), Piece.of(BLACK, PAWN));
        assertFalse(checks.isInCheck(board, WHITE));
    }
}

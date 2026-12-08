package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.*;
import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

class PromotionTest {

    private final LegalMoves legal = LegalMoves.standard();

    private static Position whitePawnOnSeventh() {
        Board board = Board.empty()
                .place(Square.of("a7"), Piece.of(WHITE, PAWN))
                .place(Square.of("e1"), Piece.of(WHITE, KING))
                .place(Square.of("h8"), Piece.of(BLACK, KING));
        return new Position(board, WHITE);
    }

    @Test
    void al_llegar_a_la_ultima_fila_hay_que_elegir_pieza() {
        Position position = whitePawnOnSeventh();
        assertFalse(legal.isLegal(position, Move.of("a7", "a8")));
        for (PieceType choice : new PieceType[]{QUEEN, ROOK, BISHOP, KNIGHT}) {
            assertTrue(legal.isLegal(position, Move.promoting("a7", "a8", choice)));
        }
    }

    @Test
    void el_peon_se_convierte_en_la_pieza_elegida() {
        Position after = whitePawnOnSeventh().apply(Move.promoting("a7", "a8", KNIGHT));
        assertEquals(Piece.of(WHITE, KNIGHT), after.board().at(Square.of("a8")).orElseThrow());
        assertTrue(after.board().isEmpty(Square.of("a7")));
    }

    @Test
    void tambien_se_corona_capturando() {
        Board board = whitePawnOnSeventh().board().place(Square.of("b8"), Piece.of(BLACK, ROOK));
        Position position = new Position(board, WHITE);
        assertTrue(legal.isLegal(position, Move.promoting("a7", "b8", QUEEN)));
    }

    @Test
    void no_se_puede_coronar_en_rey_ni_en_peon() {
        assertThrows(IllegalArgumentException.class, () -> Move.promoting("a7", "a8", KING));
        assertThrows(IllegalArgumentException.class, () -> Move.promoting("a7", "a8", PAWN));
    }

    @Test
    void el_peon_negro_corona_en_la_primera_fila() {
        Board board = Board.empty()
                .place(Square.of("h2"), Piece.of(BLACK, PAWN))
                .place(Square.of("a8"), Piece.of(BLACK, KING))
                .place(Square.of("e3"), Piece.of(WHITE, KING));
        Position after = new Position(board, BLACK).apply(Move.promoting("h2", "h1", QUEEN));
        assertEquals(Piece.of(BLACK, QUEEN), after.board().at(Square.of("h1")).orElseThrow());
    }
}

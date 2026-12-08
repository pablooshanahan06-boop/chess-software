package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.*;
import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

class CastlingTest {

    private final LegalMoves legal = LegalMoves.standard();

    /** Rey y torres blancas en su sitio, rey negro lejos, y todos los enroques permitidos. */
    private static Board readyToCastle() {
        return Board.empty()
                .place(Square.of("e1"), Piece.of(WHITE, KING))
                .place(Square.of("h1"), Piece.of(WHITE, ROOK))
                .place(Square.of("a1"), Piece.of(WHITE, ROOK))
                .place(Square.of("e8"), Piece.of(BLACK, KING));
    }

    private static Position white(Board board) {
        return new Position(board, WHITE, CastlingRights.all());
    }

    @Test
    void con_el_camino_libre_se_puede_enrocar_a_los_dos_lados() {
        Position position = white(readyToCastle());
        assertTrue(legal.isLegal(position, Move.of("e1", "g1")));
        assertTrue(legal.isLegal(position, Move.of("e1", "c1")));
    }

    @Test
    void el_enroque_corto_mueve_tambien_la_torre() {
        Position after = white(readyToCastle()).apply(Move.of("e1", "g1"));
        assertEquals(Piece.of(WHITE, KING), after.board().at(Square.of("g1")).orElseThrow());
        assertEquals(Piece.of(WHITE, ROOK), after.board().at(Square.of("f1")).orElseThrow());
        assertTrue(after.board().isEmpty(Square.of("h1")));
    }

    @Test
    void el_enroque_largo_lleva_la_torre_a_d1() {
        Position after = white(readyToCastle()).apply(Move.of("e1", "c1"));
        assertEquals(Piece.of(WHITE, KING), after.board().at(Square.of("c1")).orElseThrow());
        assertEquals(Piece.of(WHITE, ROOK), after.board().at(Square.of("d1")).orElseThrow());
        assertTrue(after.board().isEmpty(Square.of("a1")));
    }

    @Test
    void no_se_enroca_con_piezas_en_medio() {
        assertFalse(legal.isLegal(Position.initial(), Move.of("e1", "g1")));
    }

    @Test
    void no_se_enroca_estando_en_jaque() {
        Board board = readyToCastle().remove(Square.of("e8"))
                .place(Square.of("e7"), Piece.of(BLACK, ROOK))
                .place(Square.of("a8"), Piece.of(BLACK, KING));
        assertFalse(legal.isLegal(white(board), Move.of("e1", "g1")));
    }

    @Test
    void el_rey_no_puede_pasar_por_una_casilla_atacada() {
        // La torre negra de f8 ataca f1, por donde pasa el rey en el enroque corto.
        Board board = readyToCastle().place(Square.of("f8"), Piece.of(BLACK, ROOK));
        Position position = white(board);
        assertFalse(legal.isLegal(position, Move.of("e1", "g1")));
        assertTrue(legal.isLegal(position, Move.of("e1", "c1")));
    }

    @Test
    void mover_el_rey_hace_perder_los_dos_enroques() {
        Position after = white(readyToCastle()).apply(Move.of("e1", "e2"));
        assertFalse(after.castling().kingSide(WHITE));
        assertFalse(after.castling().queenSide(WHITE));
        assertTrue(after.castling().kingSide(BLACK));
    }

    @Test
    void mover_una_torre_solo_quita_el_enroque_de_su_lado() {
        Position after = white(readyToCastle()).apply(Move.of("h1", "h2"));
        assertFalse(after.castling().kingSide(WHITE));
        assertTrue(after.castling().queenSide(WHITE));
    }

    @Test
    void sin_derecho_de_enroque_no_se_puede_enrocar() {
        Position position = new Position(readyToCastle(), WHITE, CastlingRights.none());
        assertFalse(legal.isLegal(position, Move.of("e1", "g1")));
    }
}

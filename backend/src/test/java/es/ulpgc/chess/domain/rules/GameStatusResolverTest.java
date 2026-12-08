package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.*;
import org.junit.jupiter.api.Test;

import static es.ulpgc.chess.domain.Color.BLACK;
import static es.ulpgc.chess.domain.Color.WHITE;
import static es.ulpgc.chess.domain.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

class GameStatusResolverTest {

    private final LegalMoves legal = LegalMoves.standard();
    private final GameStatusResolver resolver = new GameStatusResolver(legal, legal.checks());

    @Test
    void al_empezar_la_partida_esta_en_juego() {
        assertEquals(GameStatus.IN_PROGRESS, resolver.statusOf(Position.initial()));
    }

    @Test
    void mate_del_pasillo() {
        // Rey negro en g8 encerrado por sus peones y torre blanca en e8.
        Board board = Board.empty()
                .place(Square.of("g8"), Piece.of(BLACK, KING))
                .place(Square.of("f7"), Piece.of(BLACK, PAWN))
                .place(Square.of("g7"), Piece.of(BLACK, PAWN))
                .place(Square.of("h7"), Piece.of(BLACK, PAWN))
                .place(Square.of("e8"), Piece.of(WHITE, ROOK))
                .place(Square.of("g1"), Piece.of(WHITE, KING));
        assertEquals(GameStatus.CHECKMATE, resolver.statusOf(new Position(board, BLACK)));
    }

    @Test
    void jaque_con_salida_no_es_mate() {
        Board board = Board.empty()
                .place(Square.of("g8"), Piece.of(BLACK, KING))
                .place(Square.of("e8"), Piece.of(WHITE, ROOK))
                .place(Square.of("g1"), Piece.of(WHITE, KING));
        assertEquals(GameStatus.CHECK, resolver.statusOf(new Position(board, BLACK)));
    }

    @Test
    void ahogado_rey_sin_jaque_y_sin_movimientos() {
        // Rey negro en a8; la dama blanca en b6 le quita todas las casillas sin darle jaque.
        Board board = Board.empty()
                .place(Square.of("a8"), Piece.of(BLACK, KING))
                .place(Square.of("b6"), Piece.of(WHITE, QUEEN))
                .place(Square.of("e1"), Piece.of(WHITE, KING));
        GameStatus status = resolver.statusOf(new Position(board, BLACK));
        assertEquals(GameStatus.STALEMATE, status);
        assertTrue(status.isFinished());
    }
}

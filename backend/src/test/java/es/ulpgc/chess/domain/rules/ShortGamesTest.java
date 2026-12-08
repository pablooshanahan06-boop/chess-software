package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.Square;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Partidas cortas jugadas desde la posición inicial. Cada movimiento tiene que ser legal,
 * así se prueba el motor de reglas completo y no solo posiciones montadas a mano.
 */
class ShortGamesTest {

    private final LegalMoves legal = LegalMoves.standard();
    private final GameStatusResolver resolver = new GameStatusResolver(legal, legal.checks());

    /** Juega los movimientos ("e2e4", "e7e8q"...) comprobando que cada uno es legal. */
    private Position play(String... moves) {
        Position position = Position.initial();
        for (String text : moves) {
            Move move = parse(text);
            assertTrue(legal.isLegal(position, move), "Movimiento ilegal: " + text);
            position = position.apply(move);
        }
        return position;
    }

    private static Move parse(String text) {
        Move plain = Move.of(text.substring(0, 2), text.substring(2, 4));
        if (text.length() == 4) {
            return plain;
        }
        PieceType promotion = switch (text.charAt(4)) {
            case 'q' -> PieceType.QUEEN;
            case 'r' -> PieceType.ROOK;
            case 'b' -> PieceType.BISHOP;
            default -> PieceType.KNIGHT;
        };
        return Move.promoting(plain.from(), plain.to(), promotion);
    }

    @Test
    void mate_del_loco_en_dos_jugadas() {
        Position end = play("f2f3", "e7e5", "g2g4", "d8h4");
        assertEquals(GameStatus.CHECKMATE, resolver.statusOf(end));
    }

    @Test
    void mate_del_pastor() {
        Position end = play("e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7");
        assertEquals(GameStatus.CHECKMATE, resolver.statusOf(end));
    }

    @Test
    void si_el_negro_defiende_bien_no_hay_mate_del_pastor() {
        Position end = play("e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g7g6");
        assertFalse(legal.isLegal(end, Move.of("h5", "f7")), "La dama ya no llega a f7");
        assertEquals(GameStatus.IN_PROGRESS, resolver.statusOf(end));
    }

    @Test
    void apertura_italiana_con_enroque_corto_de_las_dos_partes() {
        Position end = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "e1g1", "g8f6", "d2d3", "e8g8");
        assertFalse(end.castling().kingSide(Color.WHITE));
        assertFalse(end.castling().kingSide(Color.BLACK));
        assertEquals(GameStatus.IN_PROGRESS, resolver.statusOf(end));
    }

    @Test
    void un_peon_llega_a_coronar_en_una_partida_real() {
        Position end = play("a2a4", "b7b5", "a4b5", "a7a6", "b5a6", "c8b7", "a6b7", "b8c6", "b7a8q");
        assertEquals(PieceType.QUEEN, end.board().at(Square.of("a8")).orElseThrow().type());
    }
}

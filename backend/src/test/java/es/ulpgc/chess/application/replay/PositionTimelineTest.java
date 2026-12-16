package es.ulpgc.chess.application.replay;

import es.ulpgc.chess.domain.Fen;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.Position;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class PositionTimelineTest {

    private static List<String> fens(PositionTimeline timeline) {
        List<String> fens = new ArrayList<>();
        for (Position position : timeline) {      // for-each gracias a Iterable
            fens.add(Fen.write(position));
        }
        return fens;
    }

    @Test
    void sin_jugadas_solo_tiene_la_posicion_inicial() {
        PositionTimeline timeline = new PositionTimeline(List.of());
        assertEquals(1, timeline.size());
        assertEquals(List.of(Fen.write(Position.initial())), fens(timeline));
    }

    @Test
    void devuelve_una_posicion_por_jugada_mas_la_inicial() {
        PositionTimeline timeline = new PositionTimeline(List.of(Move.of("e2", "e4"), Move.of("e7", "e5")));
        List<String> fens = fens(timeline);

        assertEquals(3, timeline.size());
        assertEquals(3, fens.size());
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3", fens.get(1));
        assertEquals("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6", fens.get(2));
    }

    @Test
    void la_ultima_posicion_coincide_con_aplicar_todas_las_jugadas() {
        List<Move> moves = List.of(Move.of("e2", "e4"), Move.of("e7", "e5"), Move.of("g1", "f3"),
                Move.of("b8", "c6"), Move.of("f1", "c4"), Move.of("g8", "f6"), Move.of("e1", "g1"));
        Position expected = Position.initial();
        for (Move move : moves) expected = expected.apply(move);

        List<String> fens = fens(new PositionTimeline(moves));
        assertEquals(Fen.write(expected), fens.get(fens.size() - 1));
        assertTrue(fens.get(fens.size() - 1).startsWith("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1 b kq"),
                "el enroque mueve también la torre");
    }

    @Test
    void se_puede_recorrer_varias_veces_y_avisa_al_acabar() {
        PositionTimeline timeline = new PositionTimeline(List.of(Move.of("d2", "d4")));
        assertEquals(fens(timeline), fens(timeline));

        Iterator<Position> it = timeline.iterator();
        it.next();
        it.next();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void no_le_afecta_que_cambie_la_lista_original() {
        List<Move> moves = new ArrayList<>(List.of(Move.of("e2", "e4")));
        PositionTimeline timeline = new PositionTimeline(moves);
        moves.add(Move.of("e7", "e5"));
        assertEquals(2, timeline.size());
    }
}

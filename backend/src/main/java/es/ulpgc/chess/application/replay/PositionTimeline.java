package es.ulpgc.chess.application.replay;

import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.Position;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Las posiciones por las que ha pasado una partida, de la inicial a la última.
 * No se guardan: se calculan aplicando las jugadas registradas una a una (patrón Iterator).
 * Cada recorrido empieza de cero, así que se puede recorrer tantas veces como se quiera.
 */
public final class PositionTimeline implements Iterable<Position> {

    private final List<Move> moves;

    public PositionTimeline(List<Move> moves) {
        this.moves = List.copyOf(moves);
    }

    /** Número de posiciones: la inicial más una por jugada. */
    public int size() {
        return moves.size() + 1;
    }

    @Override
    public Iterator<Position> iterator() {
        return new Iterator<>() {
            private Position current = Position.initial();
            private int returned = 0;   // posiciones ya devueltas

            @Override
            public boolean hasNext() {
                return returned <= moves.size();
            }

            @Override
            public Position next() {
                if (!hasNext()) throw new NoSuchElementException();
                if (returned > 0) current = current.apply(moves.get(returned - 1));
                returned++;
                return current;
            }
        };
    }
}

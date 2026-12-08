package es.ulpgc.chess.domain.movement;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Square;

import java.util.ArrayList;
import java.util.List;

/**
 * Generalización de las piezas que dan un solo salto fijo (caballo y rey).
 * Prueba cada desplazamiento una vez y se queda con los que caen dentro del tablero
 * en una casilla vacía o con una pieza rival.
 */
public abstract class StepRule implements MovementRule {

    protected abstract int[][] steps();

    @Override
    public List<Square> targets(Board board, Square from) {
        Color mover = board.at(from).orElseThrow().color();
        List<Square> result = new ArrayList<>();
        for (int[] step : steps()) {
            from.offset(step[0], step[1])
                    .filter(square -> board.isFreeFor(square, mover))
                    .ifPresent(result::add);
        }
        return result;
    }
}

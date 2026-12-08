package es.ulpgc.chess.domain.movement;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generalización de las piezas que se deslizan (torre, alfil y dama): avanzan en cada
 * dirección hasta el borde o hasta chocar. Si chocan con una pieza rival pueden capturarla.
 * Cada subclase solo dice cuáles son sus direcciones.
 */
public abstract class SlidingRule implements MovementRule {

    protected abstract int[][] directions();

    @Override
    public List<Square> targets(Board board, Square from) {
        Color mover = board.at(from).orElseThrow().color();
        List<Square> result = new ArrayList<>();
        for (int[] direction : directions()) {
            Optional<Square> next = from.offset(direction[0], direction[1]);
            while (next.isPresent()) {
                Square square = next.get();
                if (board.isEmpty(square)) {
                    result.add(square);
                } else {
                    if (board.isFreeFor(square, mover)) result.add(square);
                    break;
                }
                next = square.offset(direction[0], direction[1]);
            }
        }
        return result;
    }
}

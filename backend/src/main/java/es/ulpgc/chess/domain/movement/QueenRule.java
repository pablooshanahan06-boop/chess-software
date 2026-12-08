package es.ulpgc.chess.domain.movement;

/** La dama se desliza en las ocho direcciones: las de la torre más las del alfil. */
public final class QueenRule extends SlidingRule {

    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }
}

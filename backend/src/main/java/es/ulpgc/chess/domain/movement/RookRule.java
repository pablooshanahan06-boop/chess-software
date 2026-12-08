package es.ulpgc.chess.domain.movement;

/** La torre se desliza en horizontal y en vertical. */
public final class RookRule extends SlidingRule {

    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }
}

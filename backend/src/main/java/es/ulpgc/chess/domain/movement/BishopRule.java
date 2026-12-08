package es.ulpgc.chess.domain.movement;

/** El alfil se desliza en diagonal. */
public final class BishopRule extends SlidingRule {

    private static final int[][] DIRECTIONS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }
}

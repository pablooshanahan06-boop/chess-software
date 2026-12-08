package es.ulpgc.chess.domain.movement;

/** El caballo salta en "L" y le da igual lo que haya en medio. */
public final class KnightRule extends StepRule {

    private static final int[][] STEPS = {
            {1, 2}, {2, 1}, {2, -1}, {1, -2},
            {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}
    };

    @Override
    protected int[][] steps() {
        return STEPS;
    }
}

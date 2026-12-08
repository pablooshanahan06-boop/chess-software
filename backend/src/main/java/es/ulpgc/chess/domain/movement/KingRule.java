package es.ulpgc.chess.domain.movement;

/** El rey avanza una casilla en cualquier dirección. El enroque llega con las reglas de la partida. */
public final class KingRule extends StepRule {

    private static final int[][] STEPS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    protected int[][] steps() {
        return STEPS;
    }
}

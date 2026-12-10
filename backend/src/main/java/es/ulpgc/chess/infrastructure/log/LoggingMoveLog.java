package es.ulpgc.chess.infrastructure.log;

import es.ulpgc.chess.application.port.out.MoveLog;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;

import java.io.PrintStream;
import java.util.List;

/**
 * Decorator: envuelve cualquier MoveLog y escribe una traza antes de delegar.
 * El MoveLog envuelto no cambia, y quien lo usa no nota la diferencia porque
 * los dos implementan el mismo puerto.
 */
public final class LoggingMoveLog implements MoveLog {

    private final MoveLog inner;
    private final PrintStream out;

    public LoggingMoveLog(MoveLog inner) {
        this(inner, System.out);
    }

    public LoggingMoveLog(MoveLog inner, PrintStream out) {
        this.inner = inner;
        this.out = out;
    }

    @Override
    public void append(MoveRecord move) {
        out.println("[movimiento] partida " + move.gameId().value() + " #" + move.number()
                + " " + move.move() + " por " + move.player().value());
        inner.append(move);
    }

    @Override
    public List<MoveRecord> of(GameId gameId) {
        return inner.of(gameId);
    }
}

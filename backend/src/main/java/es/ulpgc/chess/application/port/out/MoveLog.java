package es.ulpgc.chess.application.port.out;

import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;

import java.util.List;

/** El registro de jugadas de cada partida. Solo se añade al final: nunca se borra ni se modifica. */
public interface MoveLog {
    void append(MoveRecord move);

    /** Las jugadas de la partida, en el orden en que se hicieron. */
    List<MoveRecord> of(GameId gameId);
}

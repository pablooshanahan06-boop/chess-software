package es.ulpgc.chess.infrastructure.events;

import es.ulpgc.chess.application.event.GameEvent;

/** Observer: quien quiera enterarse de lo que pasa en una sala. */
public interface GameListener {
    void onEvent(GameEvent event);
}

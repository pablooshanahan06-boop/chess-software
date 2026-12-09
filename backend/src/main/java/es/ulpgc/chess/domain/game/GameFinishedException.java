package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.DomainException;

public class GameFinishedException extends DomainException {

    public GameFinishedException() {
        super("La partida ya ha terminado");
    }
}

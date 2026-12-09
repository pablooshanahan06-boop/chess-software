package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.DomainException;

public class NotAPlayerException extends DomainException {

    public NotAPlayerException() {
        super("No juegas en esta partida");
    }
}

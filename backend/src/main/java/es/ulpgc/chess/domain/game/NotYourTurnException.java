package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.DomainException;

public class NotYourTurnException extends DomainException {

    public NotYourTurnException() {
        super("No es tu turno");
    }
}

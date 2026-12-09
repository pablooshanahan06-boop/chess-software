package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.DomainException;
import es.ulpgc.chess.domain.Move;

public class IllegalMoveException extends DomainException {

    public IllegalMoveException(Move move) {
        super("Movimiento ilegal: " + move);
    }
}

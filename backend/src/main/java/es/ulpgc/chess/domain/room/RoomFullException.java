package es.ulpgc.chess.domain.room;

import es.ulpgc.chess.domain.DomainException;

public class RoomFullException extends DomainException {

    public RoomFullException(RoomCode code) {
        super("La sala " + code + " ya tiene dos jugadores");
    }
}

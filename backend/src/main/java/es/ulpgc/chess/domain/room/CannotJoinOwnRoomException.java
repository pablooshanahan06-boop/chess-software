package es.ulpgc.chess.domain.room;

import es.ulpgc.chess.domain.DomainException;

public class CannotJoinOwnRoomException extends DomainException {

    public CannotJoinOwnRoomException() {
        super("No puedes unirte a tu propia sala: comparte el código con otro jugador");
    }
}

package es.ulpgc.chess.application.port.out;

import es.ulpgc.chess.domain.room.RoomCode;

public interface RoomCodeGenerator {
    RoomCode next();
}

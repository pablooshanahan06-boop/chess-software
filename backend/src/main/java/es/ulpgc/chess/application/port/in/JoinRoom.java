package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.application.command.JoinRoomCommand;
import es.ulpgc.chess.domain.room.Room;

public interface JoinRoom {
    Room join(JoinRoomCommand command);
}

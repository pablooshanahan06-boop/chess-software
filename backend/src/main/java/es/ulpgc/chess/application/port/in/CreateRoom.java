package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.application.command.CreateRoomCommand;
import es.ulpgc.chess.domain.room.Room;

public interface CreateRoom {
    Room create(CreateRoomCommand command);
}

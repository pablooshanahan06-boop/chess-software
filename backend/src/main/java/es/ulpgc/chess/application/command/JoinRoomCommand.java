package es.ulpgc.chess.application.command;

import es.ulpgc.chess.domain.room.RoomCode;
import es.ulpgc.chess.domain.user.UserId;

public record JoinRoomCommand(UserId guest, RoomCode code) {
}

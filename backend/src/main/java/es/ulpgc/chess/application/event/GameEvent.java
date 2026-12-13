package es.ulpgc.chess.application.event;

import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.room.RoomId;

import java.util.Objects;

/**
 * Aviso de que algo ha cambiado en una sala. No lleva el tablero: quien lo recibe
 * vuelve a pedir el estado, así el backend es la única fuente de verdad.
 */
public record GameEvent(Type type, RoomId roomId, GameId gameId, int moveNumber) {

    public enum Type { PLAYER_JOINED, MOVE_PLAYED }

    public GameEvent {
        Objects.requireNonNull(type);
        Objects.requireNonNull(roomId);
        Objects.requireNonNull(gameId);
    }

    public static GameEvent playerJoined(RoomId room, GameId game) {
        return new GameEvent(Type.PLAYER_JOINED, room, game, 0);
    }

    public static GameEvent movePlayed(RoomId room, GameId game, int moveNumber) {
        return new GameEvent(Type.MOVE_PLAYED, room, game, moveNumber);
    }
}

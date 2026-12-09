package es.ulpgc.chess.domain.game;

import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Move;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.room.RoomId;
import es.ulpgc.chess.domain.rules.ChessRules;
import es.ulpgc.chess.domain.rules.GameStatus;
import es.ulpgc.chess.domain.user.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Una partida entre dos usuarios. Es inmutable: jugar devuelve una partida nueva.
 * Aquí viven las reglas de la partida (turnos, quién juega, si ha terminado);
 * las reglas del tablero las pone ChessRules.
 */
public record Game(GameId id, RoomId roomId, UserId white, UserId black,
                   Position position, GameStatus status, int moveCount, Instant startedAt) {

    public Game {
        Objects.requireNonNull(id);
        Objects.requireNonNull(roomId);
        Objects.requireNonNull(white);
        Objects.requireNonNull(black);
        Objects.requireNonNull(position);
        Objects.requireNonNull(status);
        Objects.requireNonNull(startedAt);
    }

    public static Game start(GameId id, RoomId roomId, UserId white, UserId black, Instant startedAt) {
        return new Game(id, roomId, white, black, Position.initial(), GameStatus.IN_PROGRESS, 0, startedAt);
    }

    public Optional<Color> colorOf(UserId user) {
        if (white.equals(user)) return Optional.of(Color.WHITE);
        if (black.equals(user)) return Optional.of(Color.BLACK);
        return Optional.empty();
    }

    public UserId playerToMove() {
        return position.turn() == Color.WHITE ? white : black;
    }

    public boolean isFinished() {
        return status.isFinished();
    }

    /** Tras un jaque mate gana quien hizo la última jugada: el que no tiene el turno. */
    public Optional<UserId> winner() {
        if (status != GameStatus.CHECKMATE) {
            return Optional.empty();
        }
        return Optional.of(position.turn() == Color.WHITE ? black : white);
    }

    public Game play(UserId player, Move move, ChessRules rules) {
        if (isFinished()) {
            throw new GameFinishedException();
        }
        Color color = colorOf(player).orElseThrow(NotAPlayerException::new);
        if (color != position.turn()) {
            throw new NotYourTurnException();
        }
        if (!rules.isLegal(position, move)) {
            throw new IllegalMoveException(move);
        }
        Position next = position.apply(move);
        return new Game(id, roomId, white, black, next, rules.statusOf(next), moveCount + 1, startedAt);
    }
}

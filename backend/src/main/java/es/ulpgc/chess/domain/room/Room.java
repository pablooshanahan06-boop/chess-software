package es.ulpgc.chess.domain.room;

import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.user.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Una sala: la crea un anfitrión, que juega con blancas, y espera a un invitado.
 * Cuando entra el invitado la sala queda llena y empieza su partida (gameId).
 * guest y gameId son null mientras la sala espera.
 */
public record Room(RoomId id, RoomCode code, String name, UserId host,
                   UserId guest, GameId gameId, Instant createdAt) {

    public static final int MAX_NAME_LENGTH = 40;

    public Room {
        Objects.requireNonNull(id, "La sala necesita un identificador");
        Objects.requireNonNull(code, "La sala necesita un código");
        Objects.requireNonNull(host, "La sala necesita un anfitrión");
        Objects.requireNonNull(createdAt, "La sala necesita su fecha de creación");
        name = name == null ? "" : name.trim();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("El nombre de la sala debe tener entre 1 y " + MAX_NAME_LENGTH + " caracteres");
        }
    }

    public static Room create(RoomId id, RoomCode code, String name, UserId host, Instant createdAt) {
        return new Room(id, code, name, host, null, null, createdAt);
    }

    public boolean isWaiting() {
        return guest == null;
    }

    public Optional<UserId> guestId() {
        return Optional.ofNullable(guest);
    }

    public Optional<GameId> game() {
        return Optional.ofNullable(gameId);
    }

    /** El invitado entra y la sala queda asociada a la partida que empieza. */
    public Room join(UserId newGuest, GameId newGame) {
        if (!isWaiting()) {
            throw new RoomFullException(code);
        }
        if (host.equals(newGuest)) {
            throw new CannotJoinOwnRoomException();
        }
        return new Room(id, code, name, host, newGuest, newGame, createdAt);
    }
}

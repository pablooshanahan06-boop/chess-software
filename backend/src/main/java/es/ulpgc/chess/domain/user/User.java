package es.ulpgc.chess.domain.user;

import java.util.Objects;

/** Un jugador. Solo se guarda un apodo: no hay contraseñas ni datos personales. */
public record User(UserId id, String nickname) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 20;

    public User {
        Objects.requireNonNull(id, "El usuario necesita un identificador");
        nickname = nickname == null ? "" : nickname.trim();
        if (nickname.length() < MIN_LENGTH || nickname.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "El apodo debe tener entre " + MIN_LENGTH + " y " + MAX_LENGTH + " caracteres");
        }
    }
}

package es.ulpgc.chess.application.port.out;

import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;

import java.util.Optional;

/** Puerto de salida: dónde se guardan los usuarios. La aplicación no sabe si es memoria, fichero o base de datos. */
public interface UserRepository {
    void save(User user);

    Optional<User> find(UserId id);
}

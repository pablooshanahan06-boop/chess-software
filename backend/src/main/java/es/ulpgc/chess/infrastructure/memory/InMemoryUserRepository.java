package es.ulpgc.chess.infrastructure.memory;

import es.ulpgc.chess.application.port.out.UserRepository;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Adaptador de salida: guarda usuarios en memoria. Se pierde al reiniciar. */
public final class InMemoryUserRepository implements UserRepository {

    private final Map<UserId, User> users = new ConcurrentHashMap<>();

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> find(UserId id) {
        return Optional.ofNullable(users.get(id));
    }
}

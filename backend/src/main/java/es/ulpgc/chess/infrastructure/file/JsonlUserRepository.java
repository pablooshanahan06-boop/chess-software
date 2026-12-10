package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.application.port.out.UserRepository;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adapter: implementa el mismo puerto que el repositorio en memoria, pero guarda en users.jsonl.
 * Al arrancar lee el fichero entero; después cada save añade una línea. Si un usuario
 * aparece varias veces, vale la última línea.
 */
public final class JsonlUserRepository implements UserRepository {

    private final JsonlFile file;
    private final Map<UserId, User> users = new ConcurrentHashMap<>();

    public JsonlUserRepository(Path dataDir) {
        this.file = new JsonlFile(dataDir, "users.jsonl");
        for (Map<String, String> r : file.readAll()) {
            User user = new User(new UserId(r.get("id")), r.get("nickname"));
            users.put(user.id(), user);
        }
    }

    @Override
    public void save(User user) {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("id", user.id().value());
        r.put("nickname", user.nickname());
        file.append(r);
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> find(UserId id) {
        return Optional.ofNullable(users.get(id));
    }
}

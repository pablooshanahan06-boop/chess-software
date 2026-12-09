package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.port.in.RegisterUser;
import es.ulpgc.chess.application.port.out.IdGenerator;
import es.ulpgc.chess.application.port.out.UserRepository;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;

public final class RegisterUserUseCase implements RegisterUser {

    private final UserRepository users;
    private final IdGenerator ids;

    public RegisterUserUseCase(UserRepository users, IdGenerator ids) {
        this.users = users;
        this.ids = ids;
    }

    @Override
    public User register(String nickname) {
        User user = new User(new UserId(ids.next()), nickname);
        users.save(user);
        return user;
    }
}

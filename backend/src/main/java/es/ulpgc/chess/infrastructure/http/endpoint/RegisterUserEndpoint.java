package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.application.port.in.RegisterUser;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.HttpInput;
import es.ulpgc.chess.infrastructure.http.HttpReply;

/** POST /users  {"nickname": "Ana"} */
public final class RegisterUserEndpoint implements Endpoint {

    private final RegisterUser registerUser;

    public RegisterUserEndpoint(RegisterUser registerUser) {
        this.registerUser = registerUser;
    }

    @Override
    public HttpReply handle(HttpInput input) {
        String nickname = HttpInput.required(input.json(), "nickname");
        return HttpReply.created(Views.user(registerUser.register(nickname)));
    }
}

package es.ulpgc.chess.application.port.in;

import es.ulpgc.chess.domain.user.User;

/** Puerto de entrada: lo que se puede pedir a la aplicación. Un caso de uso por interfaz. */
public interface RegisterUser {
    User register(String nickname);
}

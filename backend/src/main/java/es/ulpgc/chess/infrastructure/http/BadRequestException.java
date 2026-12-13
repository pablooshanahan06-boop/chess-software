package es.ulpgc.chess.infrastructure.http;

/** La petición está mal formada: falta un campo o el JSON no se puede leer. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

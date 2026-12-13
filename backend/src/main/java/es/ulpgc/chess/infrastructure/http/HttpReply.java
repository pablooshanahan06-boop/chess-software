package es.ulpgc.chess.infrastructure.http;

/** Respuesta independiente del servidor HTTP: código y cuerpo que se enviará como JSON. */
public record HttpReply(int status, Object body) {

    public static HttpReply ok(Object body) {
        return new HttpReply(200, body);
    }

    public static HttpReply created(Object body) {
        return new HttpReply(201, body);
    }
}

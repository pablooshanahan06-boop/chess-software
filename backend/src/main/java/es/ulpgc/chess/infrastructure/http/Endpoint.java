package es.ulpgc.chess.infrastructure.http;

/**
 * Command: cada ruta de la API es un objeto con una sola operación.
 * Traduce la petición a un comando, llama al caso de uso y traduce la respuesta.
 */
public interface Endpoint {
    HttpReply handle(HttpInput input);
}

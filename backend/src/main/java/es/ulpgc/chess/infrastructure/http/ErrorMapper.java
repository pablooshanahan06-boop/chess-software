package es.ulpgc.chess.infrastructure.http;

import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.domain.DomainException;
import es.ulpgc.chess.domain.game.NotAPlayerException;

import java.util.Map;

/**
 * Traduce cada excepción a su código HTTP. Así ningún endpoint tiene try/catch:
 * los errores se deciden en un solo sitio.
 *  400 petición mal formada · 403 no eres jugador de esa partida · 404 no existe
 *  409 la regla del juego no lo permite (ilegal, no es tu turno, sala llena...) · 500 lo inesperado
 */
public final class ErrorMapper {

    public HttpReply toReply(RuntimeException e) {
        int status = statusOf(e);
        if (status == 500) {
            e.printStackTrace();
            return new HttpReply(500, Map.of("error", "Error interno del servidor"));
        }
        return new HttpReply(status, Map.of("error", e.getMessage() == null ? "Error" : e.getMessage()));
    }

    int statusOf(RuntimeException e) {
        if (e instanceof NotFoundException || e instanceof RouteNotFoundException) return 404;
        if (e instanceof NotAPlayerException) return 403;
        if (e instanceof DomainException) return 409;
        if (e instanceof BadRequestException || e instanceof IllegalArgumentException) return 400;
        return 500;
    }
}

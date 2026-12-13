package es.ulpgc.chess.infrastructure.http;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Busca el endpoint de cada petición. Para añadir una ruta se añade una clase Endpoint
 * y una entrada en el mapa: el router no se modifica (abierto/cerrado).
 */
public final class Router {

    private final Map<Route, Endpoint> routes;

    public Router(Map<Route, Endpoint> routes) {
        this.routes = new LinkedHashMap<>(routes);
    }

    public HttpReply dispatch(String method, String path, Map<String, String> query, String body) {
        for (Map.Entry<Route, Endpoint> entry : routes.entrySet()) {
            Optional<Map<String, String>> params = entry.getKey().match(method, path);
            if (params.isPresent()) {
                return entry.getValue().handle(new HttpInput(method, path, params.get(), query, body));
            }
        }
        throw new RouteNotFoundException(method, path);
    }
}

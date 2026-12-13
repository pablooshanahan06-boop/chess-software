package es.ulpgc.chess.infrastructure.http;

public class RouteNotFoundException extends RuntimeException {

    public RouteNotFoundException(String method, String path) {
        super("No existe la ruta " + method + " " + path);
    }
}

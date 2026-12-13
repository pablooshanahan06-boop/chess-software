package es.ulpgc.chess.infrastructure.http;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Método y patrón de una ruta, por ejemplo POST /games/{id}/moves. */
public record Route(String method, String pattern) {

    /** Si la petición encaja, devuelve los parámetros de la ruta ({id} → valor). */
    public Optional<Map<String, String>> match(String requestMethod, String path) {
        if (!method.equalsIgnoreCase(requestMethod)) return Optional.empty();
        String[] expected = segments(pattern);
        String[] actual = segments(path);
        if (expected.length != actual.length) return Optional.empty();

        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < expected.length; i++) {
            if (expected[i].startsWith("{") && expected[i].endsWith("}")) {
                params.put(expected[i].substring(1, expected[i].length() - 1), actual[i]);
            } else if (!expected[i].equals(actual[i])) {
                return Optional.empty();
            }
        }
        return Optional.of(params);
    }

    private static String[] segments(String path) {
        String trimmed = path.replaceAll("^/+|/+$", "");
        return trimmed.isEmpty() ? new String[0] : trimmed.split("/");
    }
}

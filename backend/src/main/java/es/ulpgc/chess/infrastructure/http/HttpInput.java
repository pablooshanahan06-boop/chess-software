package es.ulpgc.chess.infrastructure.http;

import es.ulpgc.chess.infrastructure.json.Json;

import java.util.Map;

/**
 * Lo que necesita un endpoint de la petición, sin depender de HttpExchange.
 * Si se cambia de servidor HTTP, los endpoints no cambian: solo el adaptador que crea este objeto.
 */
public record HttpInput(String method, String path, Map<String, String> pathParams,
                        Map<String, String> query, String body) {

    public HttpInput {
        pathParams = Map.copyOf(pathParams);
        query = Map.copyOf(query);
        body = body == null ? "" : body;
    }

    public String pathParam(String name) {
        String value = pathParams.get(name);
        if (value == null) throw new BadRequestException("Falta el parámetro " + name + " en la ruta");
        return value;
    }

    public Map<String, String> json() {
        if (body.isBlank()) return Map.of();
        try {
            return Json.readObject(body);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("El cuerpo no es un JSON válido: " + e.getMessage());
        }
    }

    /** Un campo obligatorio del cuerpo JSON. */
    public static String required(Map<String, String> json, String field) {
        String value = json.get(field);
        if (value == null || value.isBlank()) throw new BadRequestException("Falta el campo \"" + field + "\"");
        return value;
    }
}

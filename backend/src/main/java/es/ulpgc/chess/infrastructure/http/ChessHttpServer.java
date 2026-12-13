package es.ulpgc.chess.infrastructure.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import es.ulpgc.chess.infrastructure.json.Json;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Adaptador de entrada: el servidor HTTP que trae el JDK (jdk.httpserver).
 * Es la única clase que conoce HttpExchange; todo lo demás trabaja con HttpInput y HttpReply.
 */
public final class ChessHttpServer {

    private final Router router;
    private HttpServer server;

    public ChessHttpServer(Router router) {
        this.router = router;
    }

    /** Arranca en el puerto indicado (0 = uno libre) y devuelve el puerto real. */
    public int start(int port) {
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede abrir el puerto " + port, e);
        }
        server.createContext("/", this::handle);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        return server.getAddress().getPort();
    }

    public void stop() {
        if (server != null) server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            HttpReply reply;
            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                reply = router.dispatch(exchange.getRequestMethod(), exchange.getRequestURI().getPath(),
                        query(exchange.getRequestURI().getRawQuery()), body);
            } catch (RuntimeException e) {
                reply = failure(e);
            }
            send(exchange, reply);
        }
    }

    private HttpReply failure(RuntimeException e) {
        if (e instanceof BadRequestException) return new HttpReply(400, Map.of("error", e.getMessage()));
        if (e instanceof RouteNotFoundException) return new HttpReply(404, Map.of("error", e.getMessage()));
        return new HttpReply(500, Map.of("error", "Error interno del servidor"));
    }

    private static void send(HttpExchange exchange, HttpReply reply) throws IOException {
        byte[] bytes = Json.write(reply.body()).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(reply.status(), bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> params = new HashMap<>();
        if (raw == null || raw.isEmpty()) return params;
        for (String pair : raw.split("&")) {
            String[] parts = pair.split("=", 2);
            params.put(decode(parts[0]), parts.length > 1 ? decode(parts[1]) : "");
        }
        return params;
    }

    private static String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }
}

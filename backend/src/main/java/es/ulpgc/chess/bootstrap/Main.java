package es.ulpgc.chess.bootstrap;

import es.ulpgc.chess.infrastructure.http.ChessHttpServer;

import java.nio.file.Path;
import java.time.Clock;

/**
 * Arranque del backend.
 * Puerto: primer argumento, o la variable CHESS_PORT, o 8080.
 * Datos: la variable CHESS_DATA, o la carpeta "data" desde donde se ejecuta.
 */
public final class Main {

    private static final int DEFAULT_PORT = 8080;

    private Main() {
    }

    public static void main(String[] args) {
        int port = port(args);
        Path dataDir = Path.of(System.getenv().getOrDefault("CHESS_DATA", "data")).toAbsolutePath();

        ChessHttpServer server = ChessApp.server(dataDir, Clock.systemUTC());
        int actualPort = server.start(port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("Backend de ajedrez en http://localhost:" + actualPort);
        System.out.println("Datos en " + dataDir);
    }

    private static int port(String[] args) {
        String value = args.length > 0 ? args[0] : System.getenv("CHESS_PORT");
        if (value == null || value.isBlank()) return DEFAULT_PORT;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El puerto debe ser un número: " + value);
        }
    }
}

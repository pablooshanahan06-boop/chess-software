package es.ulpgc.chess.bootstrap;

import es.ulpgc.chess.infrastructure.http.ChessHttpServer;
import es.ulpgc.chess.infrastructure.json.Json;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Quien escucha /rooms/{id}/events se entera de que el rival ha entrado y de cada jugada. */
class RoomEventsTest {

    @TempDir
    Path dataDir;

    private ChessHttpServer server;
    private String base;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void start() {
        server = ChessApp.server(dataDir, Clock.systemUTC());
        base = "http://localhost:" + server.start(0);
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    private Map<String, String> post(String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(base + path))
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return Json.readObject(client.send(request, HttpResponse.BodyHandlers.ofString()).body());
    }

    @Test
    void the_host_hears_the_guest_join_and_the_moves() throws Exception {
        String ana = post("/users", "{\"nickname\":\"Ana\"}").get("id");
        String luis = post("/users", "{\"nickname\":\"Luis\"}").get("id");
        Map<String, String> room = post("/rooms", "{\"host\":\"" + ana + "\"}");

        // Ana abre el canal de su sala y se queda escuchando
        HttpResponse<Stream<String>> stream = client.send(
                HttpRequest.newBuilder(URI.create(base + "/rooms/" + room.get("id") + "/events")).build(),
                HttpResponse.BodyHandlers.ofLines());
        assertEquals(200, stream.statusCode());
        assertTrue(stream.headers().firstValue("Content-Type").orElse("").startsWith("text/event-stream"));
        Iterator<String> lines = stream.body().iterator();

        // Luis entra con el código y Ana mueve
        String gameId = post("/rooms/join", "{\"guest\":\"" + luis + "\",\"code\":\"" + room.get("code") + "\"}")
                .get("gameId");
        post("/games/" + gameId + "/moves", "{\"player\":\"" + ana + "\",\"from\":\"e2\",\"to\":\"e4\"}");

        List<String> events = new ArrayList<>();
        List<String> data = new ArrayList<>();
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            while (data.size() < 2) {
                String line = lines.next();
                if (line.startsWith("event: ")) events.add(line.substring("event: ".length()));
                if (line.startsWith("data: ")) data.add(line.substring("data: ".length()));
            }
        });
        stream.body().close();

        assertEquals(List.of("PLAYER_JOINED", "MOVE_PLAYED"), events);
        Map<String, String> moved = Json.readObject(data.get(1));
        assertEquals(gameId, moved.get("gameId"));
        assertEquals("1", moved.get("moveNumber"));
    }
}

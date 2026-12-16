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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Arranca el backend de verdad en un puerto libre y juega por HTTP, como lo haría el frontend. */
class HttpApiTest {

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

    private record Reply(int status, String body) {
        Map<String, String> json() {
            return Json.readObject(body);
        }
    }

    private Reply post(String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(base + path))
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return new Reply(response.statusCode(), response.body());
    }

    private Reply get(String path) throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        return new Reply(response.statusCode(), response.body());
    }

    private String move(String player, String from, String to) {
        return "{\"player\":\"" + player + "\",\"from\":\"" + from + "\",\"to\":\"" + to + "\"}";
    }

    @Test
    void two_players_create_join_and_play_over_http() throws Exception {
        Reply ana = post("/users", "{\"nickname\":\"Ana\"}");
        assertEquals(201, ana.status());
        String anaId = ana.json().get("id");
        String luisId = post("/users", "{\"nickname\":\"Luis\"}").json().get("id");

        Reply room = post("/rooms", "{\"host\":\"" + anaId + "\"}");
        assertEquals(201, room.status());
        assertEquals("Sala de Ana", room.json().get("name"));
        String code = room.json().get("code");
        assertTrue(get("/rooms").body().contains(code));

        Reply joined = post("/rooms/join", "{\"guest\":\"" + luisId + "\",\"code\":\"" + code + "\"}");
        assertEquals(200, joined.status());
        String gameId = joined.json().get("gameId");
        assertNotNull(gameId);

        Reply played = post("/games/" + gameId + "/moves", move(anaId, "e2", "e4"));
        assertEquals(200, played.status());
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3", played.json().get("fen"));

        assertEquals("BLACK", get("/games/" + gameId).json().get("turn"));
        assertTrue(get("/games/" + gameId + "/moves").body().contains("\"from\":\"e2\""));
    }

    @Test
    void errors_come_back_with_their_status_and_a_message() throws Exception {
        String anaId = post("/users", "{\"nickname\":\"Ana\"}").json().get("id");
        String luisId = post("/users", "{\"nickname\":\"Luis\"}").json().get("id");
        String code = post("/rooms", "{\"host\":\"" + anaId + "\"}").json().get("code");
        String gameId = post("/rooms/join", "{\"guest\":\"" + luisId + "\",\"code\":\"" + code + "\"}")
                .json().get("gameId");

        Reply notYourTurn = post("/games/" + gameId + "/moves", move(luisId, "e7", "e5"));
        assertEquals(409, notYourTurn.status());
        assertEquals("No es tu turno", notYourTurn.json().get("error"));

        assertEquals(409, post("/games/" + gameId + "/moves", move(anaId, "e2", "e5")).status());
        assertEquals(403, post("/games/" + gameId + "/moves", move("intruso", "e2", "e4")).status());
        assertEquals(400, post("/games/" + gameId + "/moves", move(anaId, "z9", "e4")).status());
        assertEquals(400, post("/users", "{\"nickname\":").status());
        assertEquals(404, get("/games/no-existe").status());
        assertEquals(404, get("/no-existe").status());
        assertEquals(409, post("/rooms/join", "{\"guest\":\"" + anaId + "\",\"code\":\"" + code + "\"}").status());
    }

    @Test
    void the_timeline_replays_every_position_of_the_game() throws Exception {
        String anaId = post("/users", "{\"nickname\":\"Ana\"}").json().get("id");
        String luisId = post("/users", "{\"nickname\":\"Luis\"}").json().get("id");
        String code = post("/rooms", "{\"host\":\"" + anaId + "\"}").json().get("code");
        String gameId = post("/rooms/join", "{\"guest\":\"" + luisId + "\",\"code\":\"" + code + "\"}")
                .json().get("gameId");
        post("/games/" + gameId + "/moves", move(anaId, "e2", "e4"));
        String lastFen = post("/games/" + gameId + "/moves", move(luisId, "e7", "e5")).json().get("fen");

        Reply timeline = get("/games/" + gameId + "/timeline");
        assertEquals(200, timeline.status());
        assertTrue(timeline.body().startsWith("[{\"ply\":0,\"fen\":\"rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -\"}"));
        assertTrue(timeline.body().endsWith("{\"ply\":2,\"fen\":\"" + lastFen + "\"}]"));
        assertEquals(404, get("/games/no-existe/timeline").status());
    }
}

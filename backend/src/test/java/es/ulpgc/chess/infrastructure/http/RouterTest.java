package es.ulpgc.chess.infrastructure.http;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RouterTest {

    @Test
    void a_route_captures_its_parameters() {
        Route route = new Route("POST", "/games/{id}/moves");
        assertEquals(Optional.of(Map.of("id", "abc")), route.match("POST", "/games/abc/moves"));
        assertEquals(Optional.of(Map.of("id", "abc")), route.match("post", "/games/abc/moves/"));
        assertTrue(route.match("GET", "/games/abc/moves").isEmpty());
        assertTrue(route.match("POST", "/games/abc").isEmpty());
    }

    @Test
    void the_router_calls_the_matching_endpoint() {
        // Endpoint como lambda: es una interfaz con un solo método
        Router router = new Router(Map.of(
                new Route("GET", "/ping"), input -> HttpReply.ok("pong"),
                new Route("GET", "/echo/{text}"), input -> HttpReply.ok(input.pathParam("text"))));

        assertEquals(HttpReply.ok("pong"), router.dispatch("GET", "/ping", Map.of(), ""));
        assertEquals(HttpReply.ok("hola"), router.dispatch("GET", "/echo/hola", Map.of(), ""));
        assertThrows(RouteNotFoundException.class, () -> router.dispatch("GET", "/nada", Map.of(), ""));
    }
}

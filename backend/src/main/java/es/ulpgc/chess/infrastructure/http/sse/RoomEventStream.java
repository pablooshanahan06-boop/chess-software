package es.ulpgc.chess.infrastructure.http.sse;

import com.sun.net.httpserver.HttpExchange;
import es.ulpgc.chess.application.event.GameEvent;
import es.ulpgc.chess.domain.room.RoomId;
import es.ulpgc.chess.infrastructure.events.GameListener;
import es.ulpgc.chess.infrastructure.events.RoomBroadcaster;
import es.ulpgc.chess.infrastructure.json.Json;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * GET /rooms/{id}/events: deja la conexión abierta y envía cada evento de la sala
 * con el formato Server-Sent Events ("event: ...", "data: ...", línea en blanco).
 * Cada conexión ocupa un hilo virtual que espera en una cola, así que esperar es barato.
 * Cada cierto tiempo se manda un comentario vacío: si el navegador ya se fue, la escritura
 * falla y el oyente se da de baja.
 */
public final class RoomEventStream {

    private final RoomBroadcaster broadcaster;
    private final Duration heartbeat;

    public RoomEventStream(RoomBroadcaster broadcaster, Duration heartbeat) {
        this.broadcaster = broadcaster;
        this.heartbeat = heartbeat;
    }

    public void open(HttpExchange exchange, RoomId room) {
        BlockingQueue<GameEvent> queue = new LinkedBlockingQueue<>();
        GameListener listener = queue::offer;
        broadcaster.subscribe(room, listener);   // antes de responder, para no perder ningún evento
        try (exchange) {
            exchange.getResponseHeaders().add("Content-Type", "text/event-stream; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-cache");
            exchange.sendResponseHeaders(200, 0);
            OutputStream out = exchange.getResponseBody();
            write(out, ": conectado\n\n");
            while (true) {
                GameEvent event = queue.poll(heartbeat.toMillis(), TimeUnit.MILLISECONDS);
                write(out, event == null ? ": ping\n\n" : format(event));
            }
        } catch (IOException e) {
            // el cliente ha cerrado la conexión
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            broadcaster.unsubscribe(room, listener);
        }
    }

    static String format(GameEvent event) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("type", event.type().name());
        data.put("roomId", event.roomId().value());
        data.put("gameId", event.gameId().value());
        data.put("moveNumber", event.moveNumber());
        return "event: " + event.type().name() + "\ndata: " + Json.write(data) + "\n\n";
    }

    private static void write(OutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }
}

package es.ulpgc.chess.infrastructure.events;

import es.ulpgc.chess.application.event.GameEvent;
import es.ulpgc.chess.application.port.out.EventPublisher;
import es.ulpgc.chess.domain.room.RoomId;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observable: guarda los oyentes de cada sala y les reenvía cada evento.
 * Solo conoce la interfaz GameListener, nunca la conexión HTTP concreta.
 * CopyOnWriteArrayList permite que alguien se dé de baja mientras se recorre la lista.
 */
public final class RoomBroadcaster implements EventPublisher {

    private final Map<RoomId, List<GameListener>> listeners = new ConcurrentHashMap<>();

    public void subscribe(RoomId room, GameListener listener) {
        listeners.computeIfAbsent(room, r -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public void unsubscribe(RoomId room, GameListener listener) {
        List<GameListener> list = listeners.get(room);
        if (list != null) list.remove(listener);
    }

    public int listenersOf(RoomId room) {
        return listeners.getOrDefault(room, List.of()).size();
    }

    @Override
    public void publish(GameEvent event) {
        listeners.getOrDefault(event.roomId(), List.of()).forEach(l -> l.onEvent(event));
    }
}

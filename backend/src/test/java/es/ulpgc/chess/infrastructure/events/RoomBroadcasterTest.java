package es.ulpgc.chess.infrastructure.events;

import es.ulpgc.chess.application.event.GameEvent;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.room.RoomId;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoomBroadcasterTest {

    private final RoomId room = new RoomId("sala-1");
    private final RoomId other = new RoomId("sala-2");
    private final GameEvent event = GameEvent.movePlayed(room, new GameId("g1"), 1);

    @Test
    void only_the_listeners_of_that_room_hear_the_event() {
        var broadcaster = new RoomBroadcaster();
        List<GameEvent> host = new ArrayList<>();
        List<GameEvent> guest = new ArrayList<>();
        List<GameEvent> stranger = new ArrayList<>();
        broadcaster.subscribe(room, host::add);
        broadcaster.subscribe(room, guest::add);
        broadcaster.subscribe(other, stranger::add);

        broadcaster.publish(event);

        assertEquals(List.of(event), host);
        assertEquals(List.of(event), guest);
        assertEquals(List.of(), stranger);
    }

    @Test
    void an_unsubscribed_listener_hears_nothing_more() {
        var broadcaster = new RoomBroadcaster();
        List<GameEvent> heard = new ArrayList<>();
        GameListener listener = heard::add;
        broadcaster.subscribe(room, listener);
        broadcaster.unsubscribe(room, listener);

        broadcaster.publish(event);

        assertEquals(List.of(), heard);
        assertEquals(0, broadcaster.listenersOf(room));
    }
}

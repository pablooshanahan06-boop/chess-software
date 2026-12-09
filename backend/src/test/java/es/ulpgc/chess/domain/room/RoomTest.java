package es.ulpgc.chess.domain.room;

import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.user.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    private final UserId ana = new UserId("ana");
    private final UserId luis = new UserId("luis");

    private Room newRoom() {
        return Room.create(new RoomId("r1"), RoomCode.of("abc234"), "Sala de Ana", ana, Instant.EPOCH);
    }

    @Test
    void una_sala_nueva_espera_a_un_invitado() {
        Room room = newRoom();
        assertTrue(room.isWaiting());
        assertTrue(room.game().isEmpty());
        assertEquals("ABC234", room.code().value());
    }

    @Test
    void al_entrar_el_invitado_la_sala_se_llena_y_tiene_partida() {
        Room room = newRoom().join(luis, new GameId("g1"));
        assertFalse(room.isWaiting());
        assertEquals(luis, room.guestId().orElseThrow());
        assertEquals(new GameId("g1"), room.game().orElseThrow());
    }

    @Test
    void no_entra_un_tercer_jugador() {
        Room full = newRoom().join(luis, new GameId("g1"));
        assertThrows(RoomFullException.class, () -> full.join(new UserId("eva"), new GameId("g2")));
    }

    @Test
    void el_anfitrion_no_puede_unirse_a_su_propia_sala() {
        assertThrows(CannotJoinOwnRoomException.class, () -> newRoom().join(ana, new GameId("g1")));
    }

    @Test
    void el_codigo_no_admite_caracteres_que_se_confunden() {
        assertThrows(IllegalArgumentException.class, () -> RoomCode.of("ABC10O"));
        assertThrows(IllegalArgumentException.class, () -> RoomCode.of("ABC"));
    }
}

package es.ulpgc.chess.domain;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SquareTest {

    @Test
    void se_crea_a_partir_de_su_nombre() {
        Square e4 = Square.of("e4");
        assertEquals(4, e4.file());
        assertEquals(3, e4.rank());
        assertEquals("e4", e4.name());
    }

    @Test
    void las_esquinas_son_validas() {
        assertEquals(new Square(0, 0), Square.of("a1"));
        assertEquals(new Square(7, 7), Square.of("h8"));
    }

    @Test
    void no_puede_existir_fuera_del_tablero() {
        assertThrows(IllegalArgumentException.class, () -> Square.of("i9"));
        assertThrows(IllegalArgumentException.class, () -> new Square(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Square(0, 8));
    }

    @Test
    void rechaza_nombres_mal_formados() {
        assertThrows(IllegalArgumentException.class, () -> Square.of("e"));
        assertThrows(IllegalArgumentException.class, () -> Square.of(null));
    }

    @Test
    void desplazarse_dentro_del_tablero_da_la_casilla_nueva() {
        assertEquals(Optional.of(Square.of("f6")), Square.of("e4").offset(1, 2));
    }

    @Test
    void desplazarse_fuera_del_tablero_da_vacio() {
        assertTrue(Square.of("h8").offset(1, 0).isEmpty());
        assertTrue(Square.of("a1").offset(0, -1).isEmpty());
    }
}

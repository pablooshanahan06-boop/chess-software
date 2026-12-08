package es.ulpgc.chess.domain.movement;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.Square;

import java.util.List;

/**
 * Contrato común de todas las piezas: a qué casillas puede ir la pieza que está en from.
 *
 * Aquí solo cuenta la geometría de la pieza y las piezas que bloquean. Si el movimiento
 * deja al rey propio en jaque se comprueba más adelante, en las reglas de la partida.
 */
public interface MovementRule {
    List<Square> targets(Board board, Square from);
}

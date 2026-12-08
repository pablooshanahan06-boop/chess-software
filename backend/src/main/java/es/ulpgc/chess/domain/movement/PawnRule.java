package es.ulpgc.chess.domain.movement;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * El peón es la única pieza que no captura como se mueve:
 * avanza recto (una casilla, o dos desde su fila de salida) solo si está vacío,
 * y captura en diagonal hacia delante solo si hay una pieza rival.
 * La captura al paso y la promoción llegan con las reglas de la partida.
 */
public final class PawnRule implements MovementRule {

    @Override
    public List<Square> targets(Board board, Square from) {
        Color mover = board.at(from).orElseThrow().color();
        int forward = mover == Color.WHITE ? 1 : -1;
        int startRank = mover == Color.WHITE ? 1 : 6;
        List<Square> result = new ArrayList<>();

        Optional<Square> one = from.offset(0, forward);
        if (one.isPresent() && board.isEmpty(one.get())) {
            result.add(one.get());
            Optional<Square> two = from.offset(0, 2 * forward);
            if (from.rank() == startRank && two.isPresent() && board.isEmpty(two.get())) {
                result.add(two.get());
            }
        }

        for (int side : new int[]{-1, 1}) {
            from.offset(side, forward)
                    .filter(square -> !board.isEmpty(square) && board.isFreeFor(square, mover))
                    .ifPresent(result::add);
        }
        return result;
    }
}

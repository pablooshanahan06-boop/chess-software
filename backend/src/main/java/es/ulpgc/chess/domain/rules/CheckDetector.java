package es.ulpgc.chess.domain.rules;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Piece;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Square;
import es.ulpgc.chess.domain.movement.MovementRules;

/** Responde a dos preguntas: ¿está atacada esta casilla? y ¿está en jaque este rey? */
public final class CheckDetector {

    private final MovementRules rules;

    public CheckDetector(MovementRules rules) {
        this.rules = rules;
    }

    public boolean isAttacked(Board board, Square target, Color attacker) {
        return board.squaresOf(attacker).stream()
                .anyMatch(from -> attacks(board, from, target));
    }

    /** Si el tablero no tiene rey de ese color (tableros de prueba), no hay jaque. */
    public boolean isInCheck(Board board, Color color) {
        return board.squaresOf(color).stream()
                .filter(square -> board.at(square).orElseThrow().type() == PieceType.KING)
                .findFirst()
                .map(king -> isAttacked(board, king, color.opposite()))
                .orElse(false);
    }

    private boolean attacks(Board board, Square from, Square target) {
        Piece piece = board.at(from).orElseThrow();
        if (piece.type() == PieceType.PAWN) {
            // El peón no ataca hacia donde avanza, sino en diagonal hacia delante.
            int forward = piece.color() == Color.WHITE ? 1 : -1;
            return target.rank() == from.rank() + forward
                    && Math.abs(target.file() - from.file()) == 1;
        }
        return rules.targets(board, from).contains(target);
    }
}

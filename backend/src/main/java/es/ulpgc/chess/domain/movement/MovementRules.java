package es.ulpgc.chess.domain.movement;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Square;

import java.util.List;
import java.util.Map;

/**
 * Elige la regla de cada tipo de pieza con un mapa, sin ningún switch.
 * Quien la usa no sabe qué pieza hay en la casilla: eso es el polimorfismo.
 */
public final class MovementRules {

    private final Map<PieceType, MovementRule> rules;

    private MovementRules(Map<PieceType, MovementRule> rules) {
        this.rules = Map.copyOf(rules);
    }

    /** Factory Method: las reglas del ajedrez normal. */
    public static MovementRules standard() {
        return new MovementRules(Map.of(
                PieceType.PAWN, new PawnRule(),
                PieceType.KNIGHT, new KnightRule(),
                PieceType.BISHOP, new BishopRule(),
                PieceType.ROOK, new RookRule(),
                PieceType.QUEEN, new QueenRule(),
                PieceType.KING, new KingRule()));
    }

    /** Casillas a las que puede ir la pieza de from. Si la casilla está vacía, ninguna. */
    public List<Square> targets(Board board, Square from) {
        return board.at(from)
                .map(piece -> rules.get(piece.type()).targets(board, from))
                .orElse(List.of());
    }
}

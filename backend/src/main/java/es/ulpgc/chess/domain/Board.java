package es.ulpgc.chess.domain;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static es.ulpgc.chess.domain.PieceType.*;

/**
 * Tablero inmutable: un mapa de casilla a pieza (las casillas vacías no aparecen).
 * Las operaciones que "cambian" el tablero devuelven un tablero nuevo
 * y dejan el original como estaba.
 */
public record Board(Map<Square, Piece> pieces) {

    private static final PieceType[] BACK_RANK =
            {ROOK, KNIGHT, BISHOP, QUEEN, KING, BISHOP, KNIGHT, ROOK};

    public Board {
        pieces = Map.copyOf(pieces);   // copia sin modificar: nadie puede cambiarlo desde fuera
    }

    public static Board empty() {
        return new Board(Map.of());
    }

    /** Factory Method: la posición de salida de una partida. */
    public static Board initial() {
        Map<Square, Piece> start = new HashMap<>();
        for (int file = 0; file < 8; file++) {
            start.put(new Square(file, 0), Piece.of(Color.WHITE, BACK_RANK[file]));
            start.put(new Square(file, 1), Piece.of(Color.WHITE, PAWN));
            start.put(new Square(file, 6), Piece.of(Color.BLACK, PAWN));
            start.put(new Square(file, 7), Piece.of(Color.BLACK, BACK_RANK[file]));
        }
        return new Board(start);
    }

    public Optional<Piece> at(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public boolean isEmpty(Square square) {
        return !pieces.containsKey(square);
    }

    public Board place(Square square, Piece piece) {
        Map<Square, Piece> copy = new HashMap<>(pieces);
        copy.put(square, piece);
        return new Board(copy);
    }

    public Board remove(Square square) {
        Map<Square, Piece> copy = new HashMap<>(pieces);
        copy.remove(square);
        return new Board(copy);
    }

    /**
     * Mueve la pieza de from a to. Si en to había una pieza, queda capturada.
     * Aquí no se comprueba si el movimiento es legal: eso es trabajo de las reglas.
     */
    public Board move(Square from, Square to) {
        Piece piece = at(from).orElseThrow(
                () -> new IllegalArgumentException("No hay ninguna pieza en " + from));
        return remove(from).place(to, piece);
    }

    /** Una pieza de ese color puede terminar aquí: la casilla está vacía o tiene una pieza rival. */
    public boolean isFreeFor(Square square, Color mover) {
        return at(square).map(piece -> piece.color() != mover).orElse(true);
    }

    public List<Square> squaresOf(Color color) {
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().color() == color)
                .map(Map.Entry::getKey)
                .toList();
    }

    public int count() {
        return pieces.size();
    }
}

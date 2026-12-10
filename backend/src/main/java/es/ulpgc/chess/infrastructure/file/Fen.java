package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.domain.Board;
import es.ulpgc.chess.domain.CastlingRights;
import es.ulpgc.chess.domain.Color;
import es.ulpgc.chess.domain.Piece;
import es.ulpgc.chess.domain.PieceType;
import es.ulpgc.chess.domain.Position;
import es.ulpgc.chess.domain.Square;

/**
 * Escribe y lee una posición en notación FEN, el formato estándar del ajedrez.
 * Solo los cuatro primeros campos: piezas, turno, enroques y casilla de captura al paso.
 * Ejemplo de la posición inicial: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"
 */
final class Fen {

    private static final String LETTERS = "pnbrqk";
    private static final PieceType[] TYPES = {
            PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN, PieceType.KING};

    private Fen() {
    }

    static String write(Position position) {
        StringBuilder out = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                var piece = position.board().at(new Square(file, rank));
                if (piece.isEmpty()) {
                    empty++;
                    continue;
                }
                if (empty > 0) out.append(empty);
                empty = 0;
                out.append(letter(piece.get()));
            }
            if (empty > 0) out.append(empty);
            if (rank > 0) out.append('/');
        }
        out.append(position.turn() == Color.WHITE ? " w " : " b ");
        out.append(castling(position.castling()));
        out.append(' ').append(position.enPassantTarget().map(Square::name).orElse("-"));
        return out.toString();
    }

    static Position read(String fen) {
        String[] parts = fen.trim().split(" ");
        if (parts.length != 4) throw new IllegalArgumentException("FEN no válido: " + fen);
        String[] ranks = parts[0].split("/");
        if (ranks.length != 8) throw new IllegalArgumentException("FEN no válido: " + fen);

        Board board = Board.empty();
        for (int i = 0; i < 8; i++) {
            int rank = 7 - i;
            int file = 0;
            for (char c : ranks[i].toCharArray()) {
                if (Character.isDigit(c)) {
                    file += c - '0';
                } else {
                    board = board.place(new Square(file, rank), piece(c));
                    file++;
                }
            }
        }
        Color turn = parts[1].equals("w") ? Color.WHITE : Color.BLACK;
        String c = parts[2];
        CastlingRights castling = new CastlingRights(c.contains("K"), c.contains("Q"), c.contains("k"), c.contains("q"));
        Square enPassant = parts[3].equals("-") ? null : Square.of(parts[3]);
        return new Position(board, turn, castling, enPassant);
    }

    private static char letter(Piece piece) {
        char c = LETTERS.charAt(indexOf(piece.type()));
        return piece.color() == Color.WHITE ? Character.toUpperCase(c) : c;
    }

    private static int indexOf(PieceType type) {
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i] == type) return i;
        }
        throw new IllegalArgumentException("Pieza desconocida: " + type);
    }

    private static Piece piece(char c) {
        int index = LETTERS.indexOf(Character.toLowerCase(c));
        if (index < 0) throw new IllegalArgumentException("Letra de pieza desconocida: " + c);
        Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
        return Piece.of(color, TYPES[index]);
    }

    private static String castling(CastlingRights rights) {
        String text = (rights.whiteKingSide() ? "K" : "") + (rights.whiteQueenSide() ? "Q" : "")
                + (rights.blackKingSide() ? "k" : "") + (rights.blackQueenSide() ? "q" : "");
        return text.isEmpty() ? "-" : text;
    }
}

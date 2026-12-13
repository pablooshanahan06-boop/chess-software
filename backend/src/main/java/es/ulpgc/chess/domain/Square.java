package es.ulpgc.chess.domain;

import java.util.Optional;

/**
 * Una casilla del tablero. file es la columna (0 = a ... 7 = h)
 * y rank la fila (0 = 1 ... 7 = 8).
 *
 * Contrato: una casilla siempre está dentro del tablero. El constructor
 * comprueba esa precondición y lanza una excepción si no se cumple.
 */
public record Square(int file, int rank) {

    public Square {
        if (!inside(file, rank)) {
            throw new IllegalArgumentException("Casilla fuera del tablero: " + file + "," + rank);
        }
    }

    public static boolean inside(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }

    /** Factory Method: crea una casilla a partir de su nombre, por ejemplo "e4". */
    public static Square of(String name) {
        if (name == null || name.length() != 2 || !inside(name.charAt(0) - 'a', name.charAt(1) - '1')) {
            throw new IllegalArgumentException("Nombre de casilla no válido: " + name);
        }
        return new Square(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    /** La casilla desplazada, o vacío si se sale del tablero. */
    public Optional<Square> offset(int fileStep, int rankStep) {
        int newFile = file + fileStep;
        int newRank = rank + rankStep;
        return inside(newFile, newRank)
                ? Optional.of(new Square(newFile, newRank))
                : Optional.empty();
    }

    public String name() {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }

    @Override
    public String toString() {
        return name();
    }
}

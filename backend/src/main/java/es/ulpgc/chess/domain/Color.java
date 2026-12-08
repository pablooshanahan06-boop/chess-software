package es.ulpgc.chess.domain;

/** Bando de una pieza o del jugador al que le toca mover. */
public enum Color {
    WHITE, BLACK;

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}

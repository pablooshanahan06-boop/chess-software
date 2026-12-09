package es.ulpgc.chess.domain.room;

/**
 * Código corto que un jugador comparte con otro para que entre en su sala.
 * Seis caracteres en mayúsculas, sin 0/O ni 1/I para que no se confundan al dictarlo.
 */
public record RoomCode(String value) {

    public static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    public static final int LENGTH = 6;

    public RoomCode {
        if (value == null || value.length() != LENGTH
                || !value.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0)) {
            throw new IllegalArgumentException("Código de sala no válido: " + value);
        }
    }

    /** Acepta el código como lo escriba el usuario: con espacios o en minúsculas. */
    public static RoomCode of(String text) {
        return new RoomCode(text == null ? null : text.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return value;
    }
}

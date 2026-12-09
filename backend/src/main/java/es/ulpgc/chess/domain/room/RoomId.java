package es.ulpgc.chess.domain.room;

public record RoomId(String value) {

    public RoomId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El identificador de sala no puede estar vacío");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

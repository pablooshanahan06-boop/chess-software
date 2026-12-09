package es.ulpgc.chess.domain.user;

public record UserId(String value) {

    public UserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El identificador de usuario no puede estar vacío");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

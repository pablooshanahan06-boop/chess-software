package es.ulpgc.chess.domain.game;

public record GameId(String value) {

    public GameId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El identificador de partida no puede estar vacío");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

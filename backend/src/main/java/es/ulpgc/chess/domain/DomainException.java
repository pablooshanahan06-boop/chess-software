package es.ulpgc.chess.domain;

/** Una regla del dominio se ha incumplido (mover fuera de turno, entrar en una sala llena...). */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}

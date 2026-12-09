package es.ulpgc.chess.application.port.out;

/** De dónde salen los identificadores nuevos. En los tests se sustituye por uno predecible. */
public interface IdGenerator {
    String next();
}

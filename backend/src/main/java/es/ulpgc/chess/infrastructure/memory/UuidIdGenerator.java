package es.ulpgc.chess.infrastructure.memory;

import es.ulpgc.chess.application.port.out.IdGenerator;

import java.util.UUID;

public final class UuidIdGenerator implements IdGenerator {

    @Override
    public String next() {
        return UUID.randomUUID().toString();
    }
}

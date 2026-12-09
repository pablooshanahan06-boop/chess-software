package es.ulpgc.chess.infrastructure.memory;

import es.ulpgc.chess.application.port.out.RoomCodeGenerator;
import es.ulpgc.chess.domain.room.RoomCode;

import java.security.SecureRandom;

/** Códigos de 6 caracteres sin letras confusas (sin I, O, 0, 1). */
public final class RandomRoomCodeGenerator implements RoomCodeGenerator {

    private final SecureRandom random = new SecureRandom();

    @Override
    public RoomCode next() {
        StringBuilder code = new StringBuilder(RoomCode.LENGTH);
        for (int i = 0; i < RoomCode.LENGTH; i++) {
            code.append(RoomCode.ALPHABET.charAt(random.nextInt(RoomCode.ALPHABET.length())));
        }
        return new RoomCode(code.toString());
    }
}

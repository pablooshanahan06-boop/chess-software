package es.ulpgc.chess.infrastructure.file;

import es.ulpgc.chess.infrastructure.json.Json;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;

/**
 * Un fichero JSON Lines: un registro por línea, solo se añade al final.
 * Añadir nunca reescribe lo anterior, así que un fallo a mitad no estropea el fichero.
 */
final class JsonlFile {

    private final Path path;

    JsonlFile(Path directory, String name) {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede crear la carpeta de datos " + directory, e);
        }
        this.path = directory.resolve(name);
    }

    synchronized void append(Map<String, String> record) {
        try {
            Files.writeString(path, Json.write(record) + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede escribir en " + path, e);
        }
    }

    synchronized List<Map<String, String>> readAll() {
        if (!Files.exists(path)) return List.of();
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8).stream()
                    .filter(line -> !line.isBlank())
                    .map(Json::readObject)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede leer " + path, e);
        }
    }
}

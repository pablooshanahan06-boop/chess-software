package es.ulpgc.chess.infrastructure.file;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Convierte un objeto JSON plano (solo textos y null) en una línea y al revés.
 * No hace falta más: cada registro guardado es un conjunto de campos de texto.
 * Así el proyecto sigue sin dependencias externas.
 */
final class JsonLine {

    private JsonLine() {
    }

    static String write(Map<String, String> fields) {
        StringBuilder out = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> field : fields.entrySet()) {
            if (!first) out.append(',');
            first = false;
            out.append(quote(field.getKey())).append(':');
            out.append(field.getValue() == null ? "null" : quote(field.getValue()));
        }
        return out.append('}').toString();
    }

    static Map<String, String> read(String line) {
        Parser parser = new Parser(line.trim());
        Map<String, String> fields = parser.object();
        parser.end();
        return fields;
    }

    private static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }

    /** Lector mínimo: recorre la línea carácter a carácter. */
    private static final class Parser {
        private final String text;
        private int pos = 0;

        Parser(String text) {
            this.text = text;
        }

        Map<String, String> object() {
            Map<String, String> fields = new LinkedHashMap<>();
            expect('{');
            skipSpaces();
            if (peek() == '}') {
                pos++;
                return fields;
            }
            do {
                skipSpaces();
                String key = string();
                skipSpaces();
                expect(':');
                skipSpaces();
                fields.put(key, value());
                skipSpaces();
            } while (consume(','));
            expect('}');
            return fields;
        }

        void end() {
            skipSpaces();
            if (pos != text.length()) throw error("sobra texto al final");
        }

        private String value() {
            if (text.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            return string();
        }

        private String string() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '"') return out.toString();
                if (c != '\\') {
                    out.append(c);
                    continue;
                }
                char escaped = next();
                switch (escaped) {
                    case '"', '\\', '/' -> out.append(escaped);
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'u' -> {
                        if (pos + 4 > text.length()) throw error("\\u incompleto");
                        out.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> throw error("escape desconocido \\" + escaped);
                }
            }
        }

        private void skipSpaces() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) pos++;
        }

        private char peek() {
            if (pos >= text.length()) throw error("la línea se acaba antes de tiempo");
            return text.charAt(pos);
        }

        private char next() {
            char c = peek();
            pos++;
            return c;
        }

        private boolean consume(char expected) {
            if (pos < text.length() && text.charAt(pos) == expected) {
                pos++;
                return true;
            }
            return false;
        }

        private void expect(char expected) {
            if (!consume(expected)) throw error("se esperaba '" + expected + "'");
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException("JSON no válido en la posición " + pos + ": " + message);
        }
    }
}

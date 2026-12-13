package es.ulpgc.chess.infrastructure.json;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON mínimo sin dependencias, compartido por los ficheros y la API HTTP.
 * Escribe mapas, listas, textos, números, booleanos y null.
 * Lee solo objetos planos: los números y booleanos se devuelven como texto.
 */
public final class Json {

    private Json() {
    }

    public static String write(Object value) {
        StringBuilder out = new StringBuilder();
        append(out, value);
        return out.toString();
    }

    public static Map<String, String> readObject(String text) {
        Parser parser = new Parser(text.trim());
        Map<String, String> fields = parser.object();
        parser.end();
        return fields;
    }

    private static void append(StringBuilder out, Object value) {
        if (value == null) {
            out.append("null");
        } else if (value instanceof String text) {
            quote(out, text);
        } else if (value instanceof Number || value instanceof Boolean) {
            out.append(value);
        } else if (value instanceof Map<?, ?> map) {
            out.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> field : map.entrySet()) {
                if (!first) out.append(',');
                first = false;
                quote(out, String.valueOf(field.getKey()));
                out.append(':');
                append(out, field.getValue());
            }
            out.append('}');
        } else if (value instanceof Collection<?> list) {
            out.append('[');
            boolean first = true;
            for (Object item : list) {
                if (!first) out.append(',');
                first = false;
                append(out, item);
            }
            out.append(']');
        } else {
            quote(out, value.toString());
        }
    }

    private static void quote(StringBuilder out, String text) {
        out.append('"');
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
        out.append('"');
    }

    /** Lector mínimo: recorre el texto carácter a carácter. */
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
            if (peek() == '"') return string();
            if (text.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            int start = pos;
            while (pos < text.length() && "-+.eE0123456789truefals".indexOf(text.charAt(pos)) >= 0) pos++;
            if (start == pos) throw error("valor no válido");
            return text.substring(start, pos);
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
            if (pos >= text.length()) throw error("el texto se acaba antes de tiempo");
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

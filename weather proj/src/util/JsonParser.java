package util;

import java.util.*;

/**
 * A lightweight, zero-dependency JSON parser.
 * Parses JSON strings into Map<String, Object>, List<Object>, String, Double, Boolean, and null.
 */
public class JsonParser {
    private final String src;
    private int pos = 0;

    private JsonParser(String src) {
        this.src = src;
    }

    public static Object parse(String json) {
        if (json == null) return null;
        return new JsonParser(json.trim()).parseValue();
    }

    private Object parseValue() {
        skipWhitespace();
        if (pos >= src.length()) {
            throw new RuntimeException("Unexpected EOF while parsing JSON");
        }
        char c = src.charAt(pos);
        if (c == '{') {
            return parseObject();
        } else if (c == '[') {
            return parseArray();
        } else if (c == '"') {
            return parseString();
        } else if (c == 't' || c == 'f') {
            return parseBoolean();
        } else if (c == 'n') {
            return parseNull();
        } else if (Character.isDigit(c) || c == '-') {
            return parseNumber();
        } else {
            throw new RuntimeException("Unexpected character '" + c + "' at position " + pos);
        }
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        consume('{');
        skipWhitespace();
        if (peek() == '}') {
            consume('}');
            return map;
        }

        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw new RuntimeException("Expected string key in object at position " + pos);
            }
            String key = parseString();
            skipWhitespace();
            consume(':');
            Object val = parseValue();
            map.put(key, val);

            skipWhitespace();
            char c = peek();
            if (c == '}') {
                consume('}');
                break;
            } else if (c == ',') {
                consume(',');
            } else {
                throw new RuntimeException("Expected ',' or '}' in object at position " + pos);
            }
        }
        return map;
    }

    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        consume('[');
        skipWhitespace();
        if (peek() == ']') {
            consume(']');
            return list;
        }

        while (true) {
            Object val = parseValue();
            list.add(val);
            skipWhitespace();
            char c = peek();
            if (c == ']') {
                consume(']');
                break;
            } else if (c == ',') {
                consume(',');
            } else {
                throw new RuntimeException("Expected ',' or ']' in array at position " + pos);
            }
        }
        return list;
    }

    private String parseString() {
        consume('"');
        StringBuilder sb = new StringBuilder();
        while (pos < src.length()) {
            char c = src.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            } else if (c == '\\') {
                if (pos >= src.length()) {
                    throw new RuntimeException("Unterminated escape sequence in string");
                }
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (pos + 4 > src.length()) {
                            throw new RuntimeException("Invalid unicode escape");
                        }
                        String hex = src.substring(pos, pos + 4);
                        sb.append((char) Integer.parseInt(hex, 16));
                        pos += 4;
                        break;
                    default:
                        sb.append(esc);
                }
            } else {
                sb.append(c);
            }
        }
        throw new RuntimeException("Unterminated string starting at position " + pos);
    }

    private Number parseNumber() {
        int start = pos;
        if (pos < src.length() && src.charAt(pos) == '-') {
            pos++;
        }
        while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
            pos++;
        }
        boolean isDouble = false;
        if (pos < src.length() && src.charAt(pos) == '.') {
            isDouble = true;
            pos++;
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
                pos++;
            }
        }
        if (pos < src.length() && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
            isDouble = true;
            pos++;
            if (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) {
                pos++;
            }
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
                pos++;
            }
        }
        String numStr = src.substring(start, pos);
        if (isDouble) {
            return Double.parseDouble(numStr);
        } else {
            try {
                return Long.parseLong(numStr);
            } catch (NumberFormatException e) {
                // Fallback to double if integer value exceeds Long limits
                return Double.parseDouble(numStr);
            }
        }
    }

    private Boolean parseBoolean() {
        if (src.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        } else if (src.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        throw new RuntimeException("Expected boolean at position " + pos);
    }

    private Object parseNull() {
        if (src.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        throw new RuntimeException("Expected null at position " + pos);
    }

    private char peek() {
        if (pos >= src.length()) return '\0';
        return src.charAt(pos);
    }

    private void consume(char expected) {
        if (pos >= src.length()) {
            throw new RuntimeException("Expected character '" + expected + "' but reached EOF");
        }
        char actual = src.charAt(pos++);
        if (actual != expected) {
            throw new RuntimeException("Expected character '" + expected + "' but got '" + actual + "' at position " + (pos - 1));
        }
    }

    private void skipWhitespace() {
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }
}

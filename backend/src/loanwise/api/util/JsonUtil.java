package loanwise.api.util;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight, zero-dependency Core Java JSON parser and serializer.
 */
public final class JsonUtil {
    private static final int MAX_SERIALIZATION_DEPTH = 16;

    private JsonUtil() {
    }

    /**
     * Parses a JSON object string into a LinkedHashMap.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        Object parsed = parseValue(json);
        if (!(parsed instanceof Map)) {
            throw new JsonParseException("Expected a JSON object at the root.");
        }
        return (Map<String, Object>) parsed;
    }

    /**
     * Parses any valid RFC 8259 JSON string into Java Maps, Lists, Strings, Numbers, Booleans, or null.
     */
    public static Object parseValue(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new JsonParseException("JSON input cannot be empty.");
        }
        Parser parser = new Parser(json);
        Object value = parser.readValue();
        parser.skipWhitespace();
        if (!parser.isAtEnd()) {
            throw new JsonParseException("Unexpected trailing character at index " + parser.pos + ".");
        }
        return value;
    }

    /**
     * Serializes a Java object (null, Map, Iterable, Array, String, Number, Boolean, LocalDateTime, or POJO) to JSON.
     */
    public static String toJson(Object value) {
        StringBuilder sb = new StringBuilder();
        writeJson(value, sb, 0);
        return sb.toString();
    }

    public static String getString(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v != null ? String.valueOf(v) : null;
    }

    public static Integer getInteger(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof Long || v instanceof Integer) {
            long lv = ((Number) v).longValue();
            if (lv < Integer.MIN_VALUE || lv > Integer.MAX_VALUE) {
                throw new JsonParseException("Field '" + key + "' is out of integer range.");
            }
            return (int) lv;
        }
        if (v instanceof BigDecimal) {
            try {
                return ((BigDecimal) v).intValueExact();
            } catch (ArithmeticException ex) {
                throw new JsonParseException("Field '" + key + "' must be an integer.", ex);
            }
        }
        throw new JsonParseException("Field '" + key + "' must be an integer.");
    }

    public static int requireInt(Map<String, Object> map, String key) {
        Integer value = getInteger(map, key);
        if (value == null) {
            throw new IllegalArgumentException("Field '" + key + "' is required.");
        }
        return value;
    }

    public static long requireLong(Map<String, Object> map, String key) {
        Long value = getLong(map, key);
        if (value == null) {
            throw new IllegalArgumentException("Field '" + key + "' is required.");
        }
        return value;
    }

    public static String getJsonText(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof String) {
            return (String) v;
        }
        return toJson(v);
    }

    public static LocalDateTime getDateTime(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof String) {
            String raw = ((String) v).trim();
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return LocalDateTime.parse(raw);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Field '" + key + "' must be a valid ISO-8601 date-time.");
            }
        }
        throw new IllegalArgumentException("Field '" + key + "' must be an ISO-8601 date-time string.");
    }

    public static Long getLong(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        throw new JsonParseException("Field '" + key + "' must be a number.");
    }

    public static BigDecimal getBigDecimal(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof BigDecimal) {
            return (BigDecimal) v;
        }
        if (v instanceof Number) {
            return new BigDecimal(v.toString());
        }
        throw new JsonParseException("Field '" + key + "' must be a decimal number.");
    }

    public static Boolean getBoolean(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        throw new JsonParseException("Field '" + key + "' must be a boolean.");
    }

    private static void writeJson(Object value, StringBuilder sb, int depth) {
        if (depth > MAX_SERIALIZATION_DEPTH) {
            throw new IllegalStateException("Maximum JSON serialization depth exceeded.");
        }
        if (value == null) {
            sb.append("null");
            return;
        }
        if (value instanceof Boolean || value instanceof Number) {
            sb.append(value.toString());
            return;
        }
        if (value instanceof CharSequence) {
            writeEscapedString(value.toString(), sb);
            return;
        }
        if (value instanceof LocalDateTime) {
            writeEscapedString(((LocalDateTime) value).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), sb);
            return;
        }
        if (value instanceof Enum<?>) {
            writeEscapedString(((Enum<?>) value).name(), sb);
            return;
        }
        if (value instanceof Map<?, ?>) {
            writeMap((Map<?, ?>) value, sb, depth + 1);
            return;
        }
        if (value instanceof Iterable<?>) {
            writeIterable((Iterable<?>) value, sb, depth + 1);
            return;
        }
        if (value.getClass().isArray()) {
            writeArray(value, sb, depth + 1);
            return;
        }
        writePojo(value, sb, depth + 1);
    }

    private static void writeMap(Map<?, ?> map, StringBuilder sb, int depth) {
        sb.append('{');
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            writeEscapedString(String.valueOf(entry.getKey()), sb);
            sb.append(':');
            writeJson(entry.getValue(), sb, depth);
        }
        sb.append('}');
    }

    private static void writeIterable(Iterable<?> items, StringBuilder sb, int depth) {
        sb.append('[');
        boolean first = true;
        for (Object item : items) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            writeJson(item, sb, depth);
        }
        sb.append(']');
    }

    private static void writeArray(Object array, StringBuilder sb, int depth) {
        sb.append('[');
        int len = Array.getLength(array);
        for (int i = 0; i < len; i++) {
            if (i > 0) {
                sb.append(',');
            }
            writeJson(Array.get(array, i), sb, depth);
        }
        sb.append(']');
    }

    private static void writePojo(Object pojo, StringBuilder sb, int depth) {
        Method[] methods = pojo.getClass().getMethods();
        Arrays.sort(methods, Comparator.comparing(Method::getName));
        Map<String, Object> props = new LinkedHashMap<>();
        for (Method m : methods) {
            if (m.getDeclaringClass() == Object.class || Modifier.isStatic(m.getModifiers())
                    || m.getParameterCount() != 0) {
                continue;
            }
            String name = m.getName();
            String propName = null;
            if (name.startsWith("get") && name.length() > 3) {
                propName = decapitalize(name.substring(3));
            } else if (name.startsWith("is") && name.length() > 2
                    && (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class)) {
                propName = decapitalize(name.substring(2));
            }
            if (propName != null) {
                try {
                    props.put(propName, m.invoke(pojo));
                } catch (Exception ex) {
                    throw new IllegalStateException("Failed to serialize property '" + propName + "'.", ex);
                }
            }
        }
        writeMap(props, sb, depth);
    }

    private static String decapitalize(String s) {
        if (s.isEmpty()) {
            return s;
        }
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    private static void writeEscapedString(String str, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    private static final class Parser {
        private final String src;
        private int pos = 0;

        Parser(String src) {
            this.src = src;
        }

        boolean isAtEnd() {
            return pos >= src.length();
        }

        void skipWhitespace() {
            while (!isAtEnd() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }

        Object readValue() {
            skipWhitespace();
            if (isAtEnd()) {
                throw new JsonParseException("Unexpected end of JSON input.");
            }
            char c = src.charAt(pos);
            return switch (c) {
                case '{' -> readObject();
                case '[' -> readArray();
                case '"' -> readString();
                case 't', 'f' -> readBoolean();
                case 'n' -> readNull();
                default -> {
                    if (c == '-' || (c >= '0' && c <= '9')) {
                        yield readNumber();
                    }
                    throw new JsonParseException("Unexpected character '" + c + "' at index " + pos + ".");
                }
            };
        }

        private Map<String, Object> readObject() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                if (!peek('"')) {
                    throw new JsonParseException("Expected object key string at index " + pos + ".");
                }
                String key = readString();
                skipWhitespace();
                expect(':');
                Object val = readValue();
                map.put(key, val);
                skipWhitespace();
                if (peek('}')) {
                    pos++;
                    return map;
                }
                expect(',');
            }
        }

        private List<Object> readArray() {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                list.add(readValue());
                skipWhitespace();
                if (peek(']')) {
                    pos++;
                    return list;
                }
                expect(',');
            }
        }

        private String readString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (!isAtEnd()) {
                char c = src.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c < 0x20) {
                    throw new JsonParseException("Unescaped control character in string at index " + (pos - 1) + ".");
                }
                if (c == '\\') {
                    if (isAtEnd()) {
                        throw new JsonParseException("Unterminated escape sequence.");
                    }
                    char esc = src.charAt(pos++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > src.length()) {
                                throw new JsonParseException("Incomplete unicode escape at index " + pos + ".");
                            }
                            String hex = src.substring(pos, pos + 4);
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException ex) {
                                throw new JsonParseException("Invalid unicode escape '\\u" + hex + "'.", ex);
                            }
                            pos += 4;
                        }
                        default -> throw new JsonParseException("Invalid escape '\\" + esc + "' at index " + (pos - 1) + ".");
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new JsonParseException("Unterminated JSON string.");
        }

        private Boolean readBoolean() {
            if (src.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (src.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            throw new JsonParseException("Invalid boolean literal at index " + pos + ".");
        }

        private Object readNull() {
            if (src.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw new JsonParseException("Invalid null literal at index " + pos + ".");
        }

        private Number readNumber() {
            int start = pos;
            if (peek('-')) {
                pos++;
            }
            if (isAtEnd() || !Character.isDigit(src.charAt(pos))) {
                throw new JsonParseException("Invalid number at index " + start + ".");
            }
            if (src.charAt(pos) == '0') {
                pos++;
            } else {
                while (!isAtEnd() && Character.isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            boolean isDecimal = false;
            if (peek('.')) {
                isDecimal = true;
                pos++;
                if (isAtEnd() || !Character.isDigit(src.charAt(pos))) {
                    throw new JsonParseException("Invalid decimal fraction at index " + pos + ".");
                }
                while (!isAtEnd() && Character.isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            if (peek('e') || peek('E')) {
                isDecimal = true;
                pos++;
                if (peek('+') || peek('-')) {
                    pos++;
                }
                if (isAtEnd() || !Character.isDigit(src.charAt(pos))) {
                    throw new JsonParseException("Invalid exponent at index " + pos + ".");
                }
                while (!isAtEnd() && Character.isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            String numStr = src.substring(start, pos);
            try {
                return isDecimal ? new BigDecimal(numStr) : Long.parseLong(numStr);
            } catch (NumberFormatException ex) {
                return new BigDecimal(numStr);
            }
        }

        private boolean peek(char expected) {
            return !isAtEnd() && src.charAt(pos) == expected;
        }

        private void expect(char expected) {
            if (isAtEnd() || src.charAt(pos) != expected) {
                throw new JsonParseException("Expected '" + expected + "' at index " + pos + ".");
            }
            pos++;
        }
    }
}

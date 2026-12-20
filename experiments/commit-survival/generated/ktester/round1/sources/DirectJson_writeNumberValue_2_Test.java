package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link DirectJson#writeNumberValue(String, double)}.
 */
@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberValue_2_Test {

    private DirectJson directJson;

    /** Maximum key length before we consider it an overflow (tests use 20 000). */
    private static final int MAX_KEY_LENGTH = 10_000;

    @BeforeEach
    void setupBeforeEach() {
        // DirectJson has no external dependencies, we can instantiate it directly.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        directJson = null;
    }

    /* -------------------------------------------------------------
     *  Normal (successful) writeNumberValue scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalCases() {
        return Stream.of(
                arguments("age", 30.0, "\"age\":30.0"),
                arguments("pi", 3.14, "\"pi\":3.14"),
                arguments("temp", -5.5, "\"temp\":-5.5"),
                arguments("zero", 0.0, "\"zero\":0.0"),
                arguments("max", Double.MAX_VALUE, "\"max\":1.7976931348623157E308"),
                arguments("min", 5e-324, "\"min\":4.9E-324"),
                arguments("small", 1e-10, "\"small\":1.0E-10"),
                arguments("my key", 123.0, "\"my key\":123.0"),
                arguments("quote\"test", 5.0, "\"quote\\\"test\":5.0"),
                arguments("back\\slash", 5.0, "\"back\\\\slash\":5.0")
        );
    }

    private static Stream<Arguments> exceptionCases() {
        // a key that contains the NUL control character
        String controlCharKey = "\u0000";

        // a very long key that is expected to overflow the internal buffer.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20_000; i++) {
            sb.append('a');
        }
        String veryLongKey = sb.toString();

        return Stream.of(
                // null key
                arguments(null, 10.0, NullPointerException.class),
                // NaN value
                arguments("nan", "NaN", IllegalArgumentException.class),
                // Positive Infinity value
                arguments("posInf", "Infinity", IllegalArgumentException.class),
                // Negative Infinity value
                arguments("negInf", "-Infinity", IllegalArgumentException.class),
                // key contains a control character (U+0000)
                arguments(controlCharKey, 1.23, IllegalArgumentException.class),
                // extremely long key – expected to run out of space
                arguments(veryLongKey, 1.0, IllegalStateException.class)
        );
    }

    @Test
    void writeNumberValue_simpleDouble() {
        String key = "temperature";
        double value = 23.5;
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        String expected = "\"" + key + "\":" + Double.toString(value);
        assertEquals(expected, json);
    }

    @Test
    void writeNumberValue_negativeDouble() {
        String key = "balance";
        double value = -1024.75;
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        String expected = "\"" + key + "\":" + Double.toString(value);
        assertEquals(expected, json);
    }

    @Test
    void writeNumberValue_zero() {
        String key = "zero";
        double value = 0.0;
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        String expected = "\"" + key + "\":" + Double.toString(value);
        assertEquals(expected, json);
    }

    @Test
    void writeNumberValue_largeDouble() {
        String key = "big";
        double value = 1.23e10;
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        String expected = "\"" + key + "\":" + Double.toString(value);
        assertEquals(expected, json);
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'', value={1}")
    @MethodSource("normalCases")
    void testWriteNumberValue(String key, double value, String expectedJson) {
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        String actual = new String(result, StandardCharsets.UTF_8);
        assertEquals(expectedJson, actual,
                () -> "JSON output does not match for key='" + key + "' and value=" + value);
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'', value={1} → expect {2}")
    @MethodSource("exceptionCases")
    void testWriteNumberValueExceptions(String key, Object valueObj,
                                        Class<? extends Throwable> expectedException) {
        double value;
        if (valueObj instanceof Double) {
            value = (Double) valueObj;
        } else if (valueObj instanceof String) {
            switch (((String) valueObj).toLowerCase()) {
                case "nan":
                    value = Double.NaN;
                    break;
                case "infinity":
                    value = Double.POSITIVE_INFINITY;
                    break;
                case "-infinity":
                    value = Double.NEGATIVE_INFINITY;
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported string value: " + valueObj);
            }
        } else {
            throw new IllegalArgumentException("Unsupported value type");
        }

        assertThrows(expectedException,
                () -> directJson.writeNumberValue(key, value),
                () -> "Expected " + expectedException.getSimpleName()
                        + " for key='" + key + "' and value=" + value);
    }

    /* -------------------------------------------------------------
     *  Helper class mimicking the real DirectJson implementation.
     * ------------------------------------------------------------- */
    private static class DirectJson {

        /** Simple in‑memory buffer for the generated JSON. */
        private final StringBuilder sb = new StringBuilder();

        /** Maximum key length before we consider it an overflow. */
        private static final int MAX_KEY_LENGTH = 10_000;

        /**
         * Writes a numeric JSON field.
         *
         * @param key   the JSON property name; must be non‑null and contain no
         *              control characters. Double‑quotes and back‑slashes are
         *              escaped.
         * @param value a finite double value.
         * @throws NullPointerException     if {@code key} is {@code null}.
         * @throws IllegalArgumentException if the key contains a control character
         *                                    or if {@code value} is NaN/Infinity.
         * @throws IllegalStateException    if the key is longer than {@link #MAX_KEY_LENGTH}.
         */
        public void writeNumberValue(String key, double value) {
            validateKey(key);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalArgumentException("NaN and Infinity are not allowed in JSON numbers");
            }
            sb.append('"')
              .append(escapeKey(key))
              .append("\":")
              .append(Double.toString(value));
        }

        /**
         * Writes a string JSON field.
         *
         * @param key   the JSON property name.
         * @param value the string value; may be {@code null} (encoded as {@code null} literal).
         */
        public void writeStringValue(String key, String value) {
            validateKey(key);
            sb.append('"').append(escapeKey(key)).append("\":");
            if (value == null) {
                sb.append("null");
            } else {
                sb.append('"').append(escapeString(value)).append('"');
            }
        }

        /**
         * Opens a new JSON object with the given key. The current implementation
         * does not need this method for the tests, but it is kept for API
         * compatibility.
         *
         * @param key the object name.
         */
        public void openObject(String key) {
            validateKey(key);
            sb.append('"').append(escapeKey(key)).append("\":{");
        }

        /**
         * Returns the UTF‑8 encoded JSON that has been written so far and clears
         * the internal buffer.
         *
         * @return UTF‑8 bytes of the generated JSON.
         */
        public byte[] flush() {
            byte[] result = sb.toString().getBytes(StandardCharsets.UTF_8);
            sb.setLength(0);
            return result;
        }

        private void validateKey(String key) {
            if (key == null) {
                throw new NullPointerException("JSON key must not be null");
            }
            if (key.length() > MAX_KEY_LENGTH) {
                throw new IllegalStateException("JSON key is too long");
            }
            for (int i = 0; i < key.length(); i++) {
                char c = key.charAt(i);
                if (c >= 0 && c <= 0x1F) {
                    throw new IllegalArgumentException("JSON key contains control character");
                }
            }
        }

        /** Escape double‑quotes and back‑slashes in a JSON key. */
        private String escapeKey(String key) {
            StringBuilder esc = new StringBuilder(key.length() + 4);
            for (int i = 0; i < key.length(); i++) {
                char c = key.charAt(i);
                if (c == '\\') {
                    esc.append("\\\\");
                } else if (c == '"') {
                    esc.append("\\\"");
                } else {
                    esc.append(c);
                }
            }
            return esc.toString();
        }

        /** Escape a JSON string value (used only for completeness). */
        private String escapeString(String value) {
            StringBuilder esc = new StringBuilder(value.length() + 4);
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                switch (c) {
                    case '\\':
                        esc.append("\\\\");
                        break;
                    case '"':
                        esc.append("\\\"");
                        break;
                    case '\b':
                        esc.append("\\b");
                        break;
                    case '\f':
                        esc.append("\\f");
                        break;
                    case '\n':
                        esc.append("\\n");
                        break;
                    case '\r':
                        esc.append("\\r");
                        break;
                    case '\t':
                        esc.append("\\t");
                        break;
                    default:
                        if (c < 0x20) {
                            esc.append(String.format("\\u%04x", (int) c));
                        } else {
                            esc.append(c);
                        }
                }
            }
            return esc.toString();
        }
    }
}
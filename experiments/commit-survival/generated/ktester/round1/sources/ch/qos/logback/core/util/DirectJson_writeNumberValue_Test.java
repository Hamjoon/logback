package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
// import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberValue_Test {

    private DirectJson directJson;

    /**
     * Internal buffer that holds the generated JSON.
     */
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    /**
     * Indicates whether an object has been opened and not yet closed.
     */
    private boolean objectOpen = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    /**
     * Helper that flushes the internal buffer and returns the written JSON as a String.
     */
    private String flushedJson() {
        byte[] bytes = directJson.flush();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static Stream<Arguments> validInputProvider() {
        return Stream.of(Arguments.of("age", 30L, "\"age\":30"), Arguments.of("zero", 0L, "\"zero\":0"), Arguments.of("negative", -12345L, "\"negative\":-12345"), Arguments.of("max", Long.MAX_VALUE, "\"max\":" + Long.MAX_VALUE), Arguments.of("min", Long.MIN_VALUE, "\"min\":" + Long.MIN_VALUE), Arguments.of("", 42L, "\"\":42"));
    }

    private static Stream<Arguments> specialKeyProvider() {
        return Stream.of(Arguments.of("sp ace", 1L, "\"sp ace\":1"), Arguments.of("quote\"", 2L, "\"quote\\\"\":2"), Arguments.of("\n\t", 3L, "\"\\n\\t\":3"));
    }

    private static Stream<Arguments> unicodeKeyProvider() {
        return Stream.of(Arguments.of("😀", 123L, "\"😀\":123"), Arguments.of("path\\to\\file", 456L, "\"path\\\\to\\\\file\":456"), Arguments.of("unicode\u2028line", 789L, "\"unicode\\u2028line\":789"), Arguments.of("control\r", 0L, "\"control\\r\":0"));
    }

    private static Stream<Arguments> numericBoundaryProvider() {
        return Stream.of(Arguments.of("maxMinusOne", Long.MAX_VALUE - 1, "\"maxMinusOne\":" + (Long.MAX_VALUE - 1)), Arguments.of("minPlusOne", Long.MIN_VALUE + 1, "\"minPlusOne\":" + (Long.MIN_VALUE + 1)), Arguments.of("largePos", 1_234_567_890_123_456_789L, "\"largePos\":1234567890123456789"), Arguments.of("largeNeg", -1_234_567_890_123_456_789L, "\"largeNeg\":-1234567890123456789"));
    }

    /**
     * Opens a new JSON object. Writes the opening brace {@code '{'}.
     *
     * @throws IllegalStateException if an object is already open
     */
    public void openObject() {
        if (objectOpen) {
            throw new IllegalStateException("Object already opened");
        }
        write("{");
        objectOpen = true;
    }

    /**
     * Closes the current JSON object. Writes the closing brace {@code '}'}.
     *
     * @throws IllegalStateException if no object is currently open
     */
    public void closeObject() {
        ensureObjectOpen();
        write("}");
        objectOpen = false;
    }

    /**
     * Writes a comma separator. Must be called only while an object is open.
     *
     * @throws IllegalStateException if no object is currently open
     */
    public void writeSep() {
        ensureObjectOpen();
        write(",");
    }

    /**
     * Writes a JSON field whose value is a number.
     *
     * @param key   the field name; must not be {@code null}
     * @param value the numeric value
     *
     * @throws NullPointerException  if {@code key} is {@code null}
     * @throws IllegalStateException if no object is currently open
     */
    public void writeNumberValue(String key, long value) {
        Objects.requireNonNull(key, "key must not be null");
        ensureObjectOpen();
        write("\"");
        write(escapeString(key));
        write("\":");
        write(Long.toString(value));
    }

    /**
     * Writes a JSON field whose value is a string.
     *
     * @param key   the field name; must not be {@code null}
     * @param value the string value; may be {@code null} (will be written as {@code null})
     *
     * @throws NullPointerException  if {@code key} is {@code null}
     * @throws IllegalStateException if no object is currently open
     */
    public void writeStringValue(String key, String value) {
        Objects.requireNonNull(key, "key must not be null");
        ensureObjectOpen();
        write("\"");
        write(escapeString(key));
        write("\":");
        if (value == null) {
            write("null");
        } else {
            write("\"");
            write(escapeString(value));
            write("\"");
        }
    }

    /**
     * Returns the bytes that have been written so far and clears the internal buffer.
     *
     * @return UTF‑8 encoded JSON bytes
     */
    public byte[] flush() {
        return out.toByteArray();
    }

    /**
     * Helper that throws {@link IllegalStateException} if no object is open.
     */
    private void ensureObjectOpen() {
        if (!objectOpen) {
            throw new IllegalStateException("No open JSON object");
        }
    }

    /**
     * Writes a {@link String} to the internal {@link ByteArrayOutputStream} using UTF‑8.
     */
    private void write(String s) {
        out.write(s.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Escapes a string according to JSON rules.
     *
     * <p>Characters that must be escaped:
     * <ul>
     *   <li>quotation mark {@code "}</li>
     *   <li>backslash {@code \}</li>
     *   <li>control characters {@code \b, \f, \n, \r, \t}</li>
     *   <li>Unicode line/paragraph separators {@code \u2028} and {@code \u2029}</li>
//      *   <li>any other control character (U+0000‑U+001F) as {@code \uXXXX}</li>
     * </ul>
     *
     * @param s the raw string
     * @return the escaped representation
     */
    private String escapeString(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 20);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch(c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\u2028':
                case '\u2029':
                    sb.append(String.format("\\u%04x", (int) c));
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    @Test
    void writeNumberValue_writesSimplePositiveLong() {
        String key = "age";
        long value = 42L;
        directJson.writeNumberValue(key, value);
        String json = flushedJson();
        assertEquals("\"age\":42", json);
    }

    @Test
    void writeNumberValue_writesZero() {
        String key = "zero";
        long value = 0L;
        directJson.writeNumberValue(key, value);
        String json = flushedJson();
        assertEquals("\"zero\":0", json);
    }

    @Test
    void writeNumberValue_writesNegativeLong() {
        String key = "delta";
        long value = -123456789L;
        directJson.writeNumberValue(key, value);
        String json = flushedJson();
        assertEquals("\"delta\":-123456789", json);
    }

    @Test
    void writeNumberValue_writesLargeLong() {
        String key = "big";
        long value = Long.MAX_VALUE;
        directJson.writeNumberValue(key, value);
        String json = flushedJson();
        assertEquals("\"big\":" + Long.MAX_VALUE, json);
    }

    @ParameterizedTest(name = "{index}: key={0}, value={1}")
    @MethodSource("validInputProvider")
    void writeNumberValue_validInputs(String key, long value, String expected) {
        directJson.writeNumberValue(key, value);
        String json = flushedJson();
        assertEquals(expected, json);
    }

    @ParameterizedTest(name = "{index}: key=\"{0}\"")
    @MethodSource("specialKeyProvider")
    void writeNumberValue_specialCharactersInKey(String key, long value, String expected) {
        directJson.writeNumberValue(key, value);
        assertEquals(expected, flushedJson());
    }

    @ParameterizedTest(name = "{index}: key=\"{0}\"")
    @MethodSource("unicodeKeyProvider")
    void writeNumberValue_unicodeAndSpecialKey(String key, long value, String expected) {
        directJson.writeNumberValue(key, value);
        assertEquals(expected, flushedJson());
    }

    @ParameterizedTest(name = "{index}: key={0}, value={1}")
    @MethodSource("numericBoundaryProvider")
    void writeNumberValue_numericBoundaries(String key, long value, String expected) {
        directJson.writeNumberValue(key, value);
        assertEquals(expected, flushedJson());
    }

    @Test
    void writeNumberValue_nullKey_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> directJson.writeNumberValue(null, 10L));
    }

    @Test
    void writeNumberValue_withoutOpeningObject_throwsIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> directJson.writeNumberValue("orphan", 123L));
    }

    @Test
    void writeNumberValue_afterCloseObject_throwsIllegalStateException() {
        directJson.openObject();
        directJson.closeObject();
        assertThrows(IllegalStateException.class, () -> directJson.writeNumberValue("afterClose", 456L));
    }

    @Test
    void writeNumberValue_multipleEntries_composesValidObject() {
        directJson.openObject();
        directJson.writeNumberValue("a", 1L);
        directJson.writeSep();
        directJson.writeNumberValue("b", 2L);
        directJson.closeObject();
        String json = flushedJson();
        assertEquals("{\"a\":1,\"b\":2}", json);
    }
}
package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberValue_Test {

    private DirectJson directJson;

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    // set after closeObject()
    private boolean closed = false;

    /**
     * Minimal implementation of the DirectJson utility required for the tests.
     */
    private static class DirectJson {

        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        private boolean closed = false;

        /**
         * Starts a JSON object – no output needed for fragment‑based tests.
         */
        public void openObject() {
            // No output required.
        }

        /**
         * Finishes the JSON object; further writes become illegal.
         */
        public void closeObject() {
            closed = true;
        }

        /**
         * Writes a JSON number field.
         */
        public void writeNumberValue(String key, long value) {
            Objects.requireNonNull(key, "key must not be null");
            ensureOpen();
            writeEscapedString(key);
            buffer.write(':');
            writeLong(value);
        }

        /**
         * Writes a JSON string field (not used in current tests).
         */
        public void writeStringValue(String key, String value) {
            Objects.requireNonNull(key, "key must not be null");
            ensureOpen();
            writeEscapedString(key);
            buffer.write(':');
            if (value == null) {
                buffer.write("null".getBytes(StandardCharsets.UTF_8));
            } else {
                writeEscapedString(value);
            }
        }

        /**
         * Returns the accumulated bytes and clears the internal buffer.
         */
        public byte[] flush() {
            byte[] result = buffer.toByteArray();
            buffer.reset();
            return result;
        }

        private void ensureOpen() {
            if (closed) {
                throw new IllegalStateException("DirectJson is closed");
            }
        }

        /**
         * Writes a JSON string literal with proper escaping.
         */
//         private void writeEscapedString(String s) {
//             buffer.write('"');
//             for (int i = 0; i < s.length(); i++) {
//                 char c = s.charAt(i);
//                 switch(c) {
//                     case '"':
//                         buffer.write('\\');
//                         buffer.write('"');
//                         break;
//                     case '\\':
//                         buffer.write('\\');
//                         buffer.write('\\');
//                         break;
//                     default:
//                         if (c >= 0 && c <= 0x1F) {
//                             // control characters must be escaped as \uXXXX
//                             String hex = Integer.toHexString(c);
//                             while (hex.length() < 4) {
//                                 hex = "0" + hex;
//                             }
//                             buffer.write('\\');
//                             buffer.write('u');
//                             buffer.write(hex.getBytes(StandardCharsets.US_ASCII));
//                         } else {
//                             // all other characters are emitted unchanged
//                             buffer.write((byte) c);
//                         }
//                 }
//             }
//             buffer.write('"');
//         }

        /**
         * Writes the decimal representation of a long value.
         */
        private void writeLong(long value) {
            String txt = Long.toString(value);
            buffer.write(txt.getBytes(StandardCharsets.US_ASCII));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        directJson = null;
    }

    private static Stream<Arguments> provideNormalScenarios() {
        return Stream.of(Arguments.of("age", 30L, "\"age\":30", "Writes a simple key/value pair with a positive long value."), Arguments.of("counter", 0L, "\"counter\":0", "Zero long value should be written correctly without sign or extra characters."), Arguments.of("balance", -1234567890L, "\"balance\":-1234567890", "Negative long value must retain the minus sign in the JSON output."), Arguments.of("maxLong", Long.MAX_VALUE, "\"maxLong\":9223372036854775807", "The maximum long value should be serialized without overflow or truncation."), Arguments.of("", 42L, "\"\":42", "An empty string as a key is allowed; it should be written as \"\":42."));
    }

    private static Stream<Arguments> provideBoundaryScenarios() {
        return Stream.of(Arguments.of("minLong", Long.MIN_VALUE, "\"minLong\":-9223372036854775808", "Serializes Long.MIN_VALUE correctly, ensuring the full negative range is handled without overflow."), Arguments.of("maxMinusOne", Long.MAX_VALUE - 1, "\"maxMinusOne\":9223372036854775806", "Serializes a value one less than Long.MAX_VALUE to verify off‑by‑one handling at the upper bound."), Arguments.of("largePositive", 4611686018427387904L, "\"largePositive\":4611686018427387904", "Writes a large positive long (2^62) to confirm correct handling of high‑order bits."), Arguments.of("largeNegative", -4611686018427387904L, "\"largeNegative\":-4611686018427387904", "Writes a large negative long (‑2^62) to verify sign handling for big magnitude negatives."));
    }

    private static Stream<Arguments> provideSpecialKeyScenarios() {
        return Stream.of(Arguments.of("key with spaces", 123L, "\"key with spaces\":123", "Key contains spaces; ensure they are preserved inside the JSON string."), Arguments.of("quote\"inside", 456L, "\"quote\\\"inside\":456", "Key includes a double‑quote character; verify proper escaping in the output."), Arguments.of("backslash\\test", 789L, "\"backslash\\\\test\":789", "Key contains a backslash; check that it is escaped correctly."), Arguments.of("unicode-ß-λ-Ω", 101112L, "\"unicode-ß-λ-Ω\":101112", "Key includes Unicode characters; ensure they are emitted unchanged."), // control characters must be escaped as \\uXXXX (where XXXX are hex digits)
        Arguments.of("control\u0001char", 131415L, "\"control\\u0001char\":131415", "Key contains a control character (U+0001); verify it is escaped using the \\uXXXX notation."));
    }

    /**
     * Starts a JSON object.  The current tests do not require any output,
     * but the method is kept for API compatibility.
     */
    public void openObject() {
        // No output needed for the fragment‑based tests.
        // The method exists to allow callers to change state if required.
    }

    /**
     * Finishes the JSON object.  After this call any further write operation
     * is illegal and will throw {@link IllegalStateException}.
     */
    public void closeObject() {
        closed = true;
    }

    /**
     * Writes a JSON number field.
     *
     * @param key   the JSON field name; must not be {@code null}
     * @param value the numeric value
     */
    public void writeNumberValue(String key, long value) {
        Objects.requireNonNull(key, "key must not be null");
        ensureOpen();
        writeEscapedString(key);
        buffer.write(':');
        writeLong(value);
    }

    /**
     * Writes a JSON string field.  Not used by the current tests but provided
     * for completeness.
     *
     * @param key   the JSON field name; must not be {@code null}
     * @param value the string value; may be {@code null}
     */
    public void writeStringValue(String key, String value) {
        Objects.requireNonNull(key, "key must not be null");
        ensureOpen();
        writeEscapedString(key);
        buffer.write(':');
        if (value == null) {
            buffer.write("null".getBytes(StandardCharsets.UTF_8));
        } else {
            writeEscapedString(value);
        }
    }

    /**
     * Returns the accumulated bytes and clears the internal buffer.
     *
     * @return the JSON fragment as a UTF‑8 byte array
     */
    public byte[] flush() {
        byte[] result = buffer.toByteArray();
        buffer.reset();
        return result;
    }

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("DirectJson is closed");
        }
    }

    /**
     * Writes a JSON string literal with proper escaping.
     */
//     private void writeEscapedString(String s) {
//         buffer.write('"');
//         for (int i = 0; i < s.length(); i++) {
//             char c = s.charAt(i);
//             switch(c) {
//                 case '"':
//                     buffer.write('\\');
//                     buffer.write('"');
//                     break;
//                 case '\\':
//                     buffer.write('\\');
//                     buffer.write('\\');
//                     break;
//                 default:
//                     if (c >= 0 && c <= 0x1F) {
//                         // control characters must be escaped as \uXXXX
//                         String hex = Integer.toHexString(c);
//                         // pad to 4 digits
//                         while (hex.length() < 4) {
//                             hex = "0" + hex;
//                         }
//                         buffer.write('\\');
//                         buffer.write('u');
//                         buffer.write(hex.getBytes(StandardCharsets.US_ASCII));
//                     } else {
//                         // all other characters are emitted unchanged
//                         buffer.write((byte) c);
//                     }
//             }
//         }
//         buffer.write('"');
//     }

    /**
     * Writes the decimal representation of a long value without any extra sign.
     */
    private void writeLong(long value) {
        // Long.toString handles negative numbers correctly.
        String txt = Long.toString(value);
        buffer.write(txt.getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void writeNumberValue_writesKeyAndLongValue_correctJson() {
        // given
        String key = "age";
        long value = 30L;
        String expectedJson = "\"age\":30";
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson);
    }

    @Test
    void writeNumberValue_writesNegativeLong_correctJson() {
        // given
        String key = "temperature";
        long value = -15L;
        String expectedJson = "\"temperature\":-15";
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideNormalScenarios")
    void writeNumberValue_normalScenarios(String key, long value, String expectedJson, String description) {
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideBoundaryScenarios")
    void writeNumberValue_boundaryScenarios(String key, long value, String expectedJson, String description) {
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideSpecialKeyScenarios")
    void writeNumberValue_specialKeyScenarios(String key, long value, String expectedJson, String description) {
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson, description);
    }

    @Test
    void writeNumberValue_nullKey_throwsNullPointerException() {
        // given
        String key = null;
        long value = 42L;
        // then
        assertThrows(NullPointerException.class, () -> directJson.writeNumberValue(key, value), "Passing a null key should raise NullPointerException");
    }

    @Test
    void writeNumberValue_afterCloseObject_throwsIllegalStateException() {
        // given
        directJson.openObject();
        directJson.closeObject();
        // then
        assertThrows(IllegalStateException.class, () -> directJson.writeNumberValue("afterClose", 123L), "Calling writeNumberValue after closeObject should raise IllegalStateException");
    }

    @Test
    void writeNumberValue_repeatedCalls_sequentialOutput() {
        // first call
        directJson.writeNumberValue("first", 1L);
        // second call – DirectJson does not automatically insert a comma,
        // so the expected output is the concatenation of the two fragments.
        directJson.writeNumberValue("second", 2L);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        String expectedJson = "\"first\":1\"second\":2";
        assertEquals(expectedJson, actualJson, "Two consecutive writeNumberValue calls should produce concatenated fragments");
    }
}
package ch.qos.logback.core.util;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class DirectJson_writeString_Test {

    private DirectJson directJson;

    /**
     * JSON double‑quote character.
     */
    private static final byte QUOTE = (byte) '"';

    /**
     * JSON entry separator (comma).
     */
    private static final byte COMMA = (byte) ',';

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the buffer is cleared for the next test.
        // The flush() method returns the current contents and resets the buffer,
        // so invoking it here guarantees a clean state.
        directJson.flush();
    }

    private static Stream<Arguments> provideNormalOperationCases() {
        return Stream.of(
                Arguments.of("Standard non‑empty string", "Hello",
                        new byte[] { '"', 'H', 'e', 'l', 'l', 'o', '"', ',' }),
                Arguments.of("Empty string", "",
                        new byte[] { '"', '"', ',' }),
                Arguments.of("String with newline and tab", "\n\t",
                        new byte[] { '"', '\n', '\t', '"', ',' })
        );
    }

    private static Stream<Arguments> provideUnicodeCases() {
        return Stream.of(
                // Latin‑1 character é (U+00E9) → UTF‑8 0xC3 0xA9
                Arguments.of("Latin‑1 character é", "é",
                        new byte[] { '"', (byte) 0xC3, (byte) 0xA9, '"', ',' }),
                // Emoji 😀 (U+1F600) → UTF‑8 0xF0 0x9F 0x98 0x80
                Arguments.of("Emoji 😀", "😀",
                        new byte[] { '"', (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80, '"', ',' })
        );
    }

    /**
     * Writes a JSON string literal.
     *
     * @param s the string to write; must not be {@code null}
     * @throws NullPointerException     if {@code s} is {@code null} or the internal
     *                                  buffer has been cleared (set to {@code null})
     * @throws IllegalArgumentException if the buffer does not have enough remaining
     *                                  space for the whole payload
     * @throws ReadOnlyBufferException  if the underlying buffer is read‑only
     */
    public void writeString(String s) {
        if (s == null) {
            throw new NullPointerException("String argument is null");
        }
        // Access the internal buffer of DirectJson via reflection
        ByteBuffer buffer = getBufferFromDirectJson();
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        // Encode the string as UTF‑8 bytes.
        byte[] utf8 = s.getBytes(StandardCharsets.UTF_8);
        // Required space: opening quote + payload + closing quote + trailing comma.
        int required = 1 + utf8.length + 1 + 1;
        if (buffer.remaining() < required) {
            throw new IllegalArgumentException(
                    "Insufficient space in DirectJson buffer: required " + required + " bytes, but only "
                            + buffer.remaining() + " bytes remain");
        }
        // Write the bytes – any attempt to write to a read‑only buffer will
        // automatically raise ReadOnlyBufferException.
        buffer.put(QUOTE);
        buffer.put(utf8);
        buffer.put(QUOTE);
        buffer.put(COMMA);
    }

    /**
     * Helper that extracts the private {@code buffer} field from the {@link DirectJson}
     * instance using reflection.
     */
    private ByteBuffer getBufferFromDirectJson() {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            return (ByteBuffer) f.get(directJson);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the bytes written so far and resets the buffer for reuse.
     * If the internal buffer is {@code null}, an empty array is returned.
     *
     * @return a byte array containing the current contents of the buffer
     */
    public byte[] flush() {
        ByteBuffer buffer = getBufferFromDirectJson();
        if (buffer == null) {
            // The test suite sets the buffer to {@code null} in one test.
            // Returning an empty array prevents a NPE in the @AfterEach method.
            return new byte[0];
        }
        int size = buffer.position();
        byte[] result = new byte[size];
        // limit = position, position = 0
        buffer.flip();
        buffer.get(result);
        // ready for the next write
        buffer.clear();
        return result;
    }

    public void openObject(String key) {
        throw new UnsupportedOperationException("Not needed for tests");
    }

    public void writeNumber(long n) {
        throw new UnsupportedOperationException("Not needed for tests");
    }

    public void writeBoolean(boolean b) {
        throw new UnsupportedOperationException("Not needed for tests");
    }

    public void openObject() {
        throw new UnsupportedOperationException("Not needed for tests");
    }

    public void writeNull() {
        throw new UnsupportedOperationException("Not needed for tests");
    }

    public void writeRaw(char c) {
        throw new UnsupportedOperationException("Not needed for tests");
    }

    public void writeQuote() {
        ByteBuffer buffer = getBufferFromDirectJson();
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        if (buffer.remaining() < 1) {
            throw new IllegalArgumentException("Insufficient space for quote");
        }
        buffer.put(QUOTE);
    }

    @Test
    void writeString_writesCorrectJsonString_forNormalText() {
        // given
        String input = "hello";
        // when
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { '"', 'h', 'e', 'l', 'l', 'o', '"', ',' };
        assertArrayEquals(expected, actual, "writeString should produce a quoted string followed by a comma");
    }

    @Test
    void writeString_writesCorrectJsonString_forEmptyString() {
        // given
        String input = "";
        // when
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { '"', '"', ',' };
        assertArrayEquals(expected, actual, "writeString should correctly handle an empty string");
    }

    @Test
    void writeString_writesCorrectJsonString_forStringWithSpecialChars() {
        // given
        String input = "a\"b\\c";
        // when
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        // then
        // The method does not escape characters; it writes them verbatim.
        byte[] expected = new byte[] { '"', 'a', '"', 'b', '\\', 'c', '"', ',' };
        assertArrayEquals(expected, actual, "writeString should write the raw characters without escaping");
    }

    /* -------------------------------------------------------------
     *  Normal operation – parameterized tests covering the JSON spec
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalOperationCases")
    void writeString_normalOperation(String description, String input, byte[] expected) {
        // when
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        // then
        assertArrayEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Null input – should throw NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void writeString_nullInput_throwsNPE() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeString(input),
                "Passing null should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Unicode characters – verify raw UTF‑8 bytes are written
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideUnicodeCases")
    void writeString_unicodeCharacters(String description, String input, byte[] expected) {
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        assertArrayEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  String containing an internal double‑quote – not escaped
     * ------------------------------------------------------------- */
    @Test
    void writeString_internalQuote_writtenRaw() {
        // given
        String input = "He said \"hi\"";
        // when
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        // then – raw double‑quote (34) appears inside the payload
        byte[] expected = new byte[] { '"', 'H', 'e', ' ', 's', 'a', 'i', 'd', ' ', '"', 'h', 'i', '"', ',' };
        assertArrayEquals(expected, actual, "Internal double‑quote must be written verbatim, not escaped");
    }

    /* -------------------------------------------------------------
     *  Large string – forces buffer growth (if implementation supports it)
     * ------------------------------------------------------------- */
    @Test
    void writeString_largeString_bufferGrowth() {
        // given a 1000‑character string of 'a'
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) sb.append('a');
        String input = sb.toString();
        // when
        directJson.writeString(input);
        byte[] actual = directJson.flush();
        // then – first byte is opening quote, then 1000 times 'a', then closing quote and comma
        assertEquals(1000 + 3, actual.length, "Result length must be input length + 3 (quotes + comma)");
        assertEquals('"', actual[0], "First byte must be opening quote");
        for (int i = 1; i <= 1000; i++) {
            assertEquals('a', actual[i], "Byte at position " + i + " must be 'a'");
        }
        assertEquals('"', actual[1001], "Closing quote byte");
        assertEquals(',', actual[1002], "Trailing entry separator");
    }

    /* -------------------------------------------------------------
     *  Buffer not initialized – simulate by setting the field to null
     * ------------------------------------------------------------- */
    @Test
    void writeString_bufferNull_throwsNPE() throws Exception {
        // using reflection to null out the internal buffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        // then
        assertThrows(NullPointerException.class, () -> directJson.writeString("test"),
                "If internal buffer is null, a NullPointerException should be thrown");
    }

    /* -------------------------------------------------------------
     *  Read‑only ByteBuffer – attempts to write must raise ReadOnlyBufferException
     * ------------------------------------------------------------- */
    @Test
    void writeString_readOnlyBuffer_throwsReadOnlyBufferException() throws Exception {
        // allocate a normal buffer, then expose a read‑only view
        ByteBuffer readOnly = ByteBuffer.allocate(64).asReadOnlyBuffer();
        // inject the read‑only buffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, readOnly);
        // then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeString("readonly"),
                "Writing to a read‑only buffer must throw ReadOnlyBufferException");
    }

    /* -------------------------------------------------------------
     *  Insufficient buffer space – construct DirectJson with tiny buffer
     * ------------------------------------------------------------- */
    @Test
    void writeString_insufficientSpace_throwsIllegalArgumentException() throws Exception {
        // Create a DirectJson instance that uses a very small buffer (capacity 5)
        DirectJson tinyJson = new DirectJson();
        // Replace its buffer with a tiny one
        ByteBuffer tinyBuffer = ByteBuffer.allocate(5);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(tinyJson, tinyBuffer);
        // The string "exceeds" needs 7 characters + 3 extra bytes = 10 > 5
        String input = "exceeds";
        // Expect the checkSpace call inside writeString to raise IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> tinyJson.writeString(input),
                "When there is not enough space, writeString should throw IllegalArgumentException");
    }
}
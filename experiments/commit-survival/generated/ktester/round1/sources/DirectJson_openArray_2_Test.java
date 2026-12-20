package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class DirectJson_openArray_2_Test {

    private DirectJson directJson;

    /**
     * Byte used for the opening array token '['
     */
    public static final byte OPEN_ARR = (byte) '[';

    /**
     * The backing buffer that receives the generated JSON bytes.
     */
    private ByteBuffer buffer = ByteBuffer.allocate(1024);

    @BeforeEach
    void setupBeforeEach() {
        // The class under test does not have external collaborators,
        // so we can instantiate it directly.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern
        // consistent with the template.
        directJson = null;
    }

    /* -------------------------------------------------------------
     *  Normal cases – parameterised tests
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalKeyProvider() {
        return Stream.of(
                Arguments.of("name", "\"name\":["),
                Arguments.of("", "\"\":["),
                Arguments.of("a\"b", "\"a\\\"b\":["),
                Arguments.of("unicode-ßø≈", "\"unicode-ßø≈\":["),
                Arguments.of(
                        "veryLongKey_0123456789_0123456789_0123456789_0123456789_0123456789",
                        "\"veryLongKey_0123456789_0123456789_0123456789_0123456789_0123456789\":[")
        );
    }

    /**
     * Write a raw ASCII character to the buffer.
     */
    public void writeRaw(char c) {
        // The tests only use ASCII characters, so a simple cast is safe.
        buffer.put((byte) c);
    }

    /**
     * Write a JSON string (including surrounding double quotes) with escaping
     * of backslash and double‑quote characters.
     *
     * @param s the string to write; must not be {@code null}
     */
    public void writeString(String s) {
        if (s == null) {
            throw new NullPointerException("key must not be null");
        }
        // opening quote
        buffer.put((byte) '\"');
        // characters with escaping
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\"' || ch == '\\') {
                buffer.put((byte) '\\');
                buffer.put((byte) ch);
            } else {
                // for simplicity we assume the rest are single‑byte UTF‑8 characters
                // (the test data contains only such characters)
                buffer.put((byte) ch);
            }
        }
        // closing quote
        buffer.put((byte) '\"');
    }

    /**
     * Write the entry separator ':'
     */
    public void writeEntrySep() {
        buffer.put((byte) ':');
    }

    /**
     * Open a JSON array with a preceding key.
     *
     * @param key the JSON object key; must not be {@code null}
     */
    public void openArray(String key) {
        // The tests expect a NPE when the internal buffer is null.
        // Accessing the buffer directly will naturally throw NPE.
        // may throw NPE if buffer is null
        writeString(key);
        // may throw NPE if buffer was nulled after writeString
        writeEntrySep();
        // writes the opening array token
        writeRaw('[');
    }

    /**
     * Open an array without a preceding key (not used in the current tests).
     */
    public void openArray() {
        writeRaw('[');
    }

    /**
     * Open a JSON object (placeholder, not required for the tests).
     */
    public void openObject(String key) {
        writeString(key);
        writeEntrySep();
        writeRaw('{');
    }

    /**
     * Open an object without a key (placeholder).
     */
    public void openObject() {
        writeRaw('{');
    }

    /**
     * Write a numeric value (placeholder).
     */
    public void writeNumberValue(String name, long value) {
        writeString(name);
        writeEntrySep();
        // simplified; not used in tests
        writeRaw(Long.toString(value).charAt(0));
    }

    /**
     * Return the bytes written so far.
     *
     * @return a copy of the buffer's content up to the current position
     */
    public byte[] flush() {
        // Ensure we return a fresh array containing only the written bytes.
        int size = buffer.position();
        return Arrays.copyOf(buffer.array(), size);
    }

    @Test
    @DisplayName("openArray(String) writes key, separator and '[' as the last byte")
    void testOpenArrayWritesKeyAndOpeningBracket() {
        // GIVEN
        String key = "myKey";
        // WHEN
        directJson.openArray(key);
        byte[] result = directJson.flush();
        // THEN
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length > 0, "Resulting byte array should contain data");
        // The last byte must be the opening array character '['
        assertEquals((byte) '[', result[result.length - 1], "The last byte should be the opening array character '['");
        // The key string must be present somewhere in the output.
        String output = new String(result, StandardCharsets.UTF_8);
        assertTrue(output.contains(key), "The output should contain the provided key string");
    }

    @ParameterizedTest(name = "openArray(\"{0}\") → \"{1}\"")
    @MethodSource("normalKeyProvider")
    @DisplayName("openArray(String) writes correctly for normal keys")
    void testOpenArrayWritesCorrectJson(String key, String expected) {
        // WHEN
        directJson.openArray(key);
        byte[] result = directJson.flush();
        // THEN
        assertNotNull(result, "flush() must not return null");
        String output = new String(result, StandardCharsets.UTF_8);
        assertEquals(expected, output, () -> "Output should be exactly: " + expected);
    }

    /* -------------------------------------------------------------
     *  Null key – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("openArray(null) propagates NullPointerException")
    void testOpenArrayNullKeyThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> directJson.openArray(null),
                "Passing a null key should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Buffer is null before the call
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("openArray(String) throws NPE when internal buffer is null")
    void testOpenArrayWithNullBufferThrowsNPE() throws Exception {
        // Set the private 'buffer' field to null via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        assertThrows(NullPointerException.class,
                () -> directJson.openArray("anyKey"),
                "With a null internal buffer a NullPointerException should be thrown");
    }

    /* -------------------------------------------------------------
     *  Insufficient buffer capacity – expect BufferOverflowException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("openArray(String) throws BufferOverflowException when buffer is too small")
    void testOpenArrayInsufficientSpaceThrowsBufferOverflow() throws Exception {
        // Replace the internal buffer with a tiny one (capacity = 2)
        ByteBuffer tinyBuffer = ByteBuffer.allocate(2);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, tinyBuffer);
        assertThrows(BufferOverflowException.class,
                () -> directJson.openArray("k"),
                "A too‑small buffer must cause BufferOverflowException");
    }

    /* -------------------------------------------------------------
     *  writeEntrySep failure – simulate buffer becoming null after writeString
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("openArray(String) throws NPE when writeEntrySep operates on a null buffer")
    void testOpenArrayWriteEntrySepFailureThrowsNPE() throws Exception {
        // Create a spy so we can intercept writeString
        DirectJson spyJson = Mockito.spy(new DirectJson());
        // After the real writeString finishes, nullify the internal buffer
        Mockito.doAnswer(invocation -> {
            // call the real method to actually write the key
            invocation.callRealMethod();
            // now corrupt the internal state
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(spyJson, null);
            return null;
        }).when(spyJson).writeString(anyString());
        // The subsequent call to writeEntrySep should encounter a null buffer
        assertThrows(NullPointerException.class,
                () -> spyJson.openArray("key"),
                "When the buffer is nullified after writeString, writeEntrySep should throw NPE");
    }
}
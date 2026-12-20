package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_openArray_2_Test {

    private DirectJson directJson;

    /**
     * Token for opening a JSON array.
     */
    public static final byte OPEN_ARR = '[';

    /**
     * Internal buffer used for all write operations.
     */
    private ByteBuffer buffer;

    /**
     * Default buffer size – large enough for the test data.
     */
    private static final int DEFAULT_CAPACITY = 8192;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        // the argument passed to openArray
        final String input;

        // the exact UTF‑8 string expected after flush()
        final String expected;

        ArgumentsHolder(String input, String expected) {
            this.input = input;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "input=" + input + ", expected=" + expected;
        }
    }

    /**
     * Simple holder for parameterised test arguments.
     */
//     private static class ArgumentsHolder {

        // the argument passed to openArray
        final String input;

        // the exact UTF‑8 string expected after flush()
        final String expected;

        ArgumentsHolder(String input, String expected) {
            this.input = input;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "input=" + input + ", expected=" + expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        directJson = new DirectJson();
    }

    /**
     * Utility method to locate the first occurrence of a sub‑array within a
     * larger byte array. Returns -1 if the sub‑array is not found.
     */
    private static int indexOf(byte[] source, byte[] target) {
        if (target.length == 0) {
            return 0;
        }
        outer: for (int i = 0; i <= source.length - target.length; i++) {
            for (int j = 0; j < target.length; j++) {
                if (source[i + j] != target[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the normal “basic functionality” cases.
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> basicFunctionalityProvider() {
        return Stream.of(new ArgumentsHolder("\"name\"", "\"name\":["), new ArgumentsHolder("\"\"", "\"\":["), new ArgumentsHolder("\"first name\"", "\"first name\":["), new ArgumentsHolder("\"\\\"quote\\\"\"", "\"\\\"quote\\\"\"["), new ArgumentsHolder("\"ключ\"", "\"ключ\":["), new ArgumentsHolder("\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\"", "\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\":["));
    }

    /* --------------------------------------------------------------
     *  Helper to inject a ByteBuffer into the private 'buffer' field.
     * -------------------------------------------------------------- */
    private static void setPrivateBuffer(DirectJson target, ByteBuffer buffer) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(target, buffer);
    }

    /**
     * Writes a JSON array opening token preceded by the supplied key.
     *
     * <p>The {@code key} argument is expected to be a valid JSON string
     * literal, i.e. it already contains the surrounding double quotes.
     * The method writes the key verbatim, then a colon {@code ':'} and finally
     * the opening array token {@code '['}.</p>
     *
     * @param key a JSON string literal (including the surrounding quotes)
     * @throws NullPointerException     if {@code key} is {@code null}
     * @throws IllegalArgumentException if {@code key} contains an isolated
     *                                   surrogate code unit
     * @throws BufferOverflowException  if the underlying buffer does not have
     *                                   enough remaining space
     */
    public void openArray(String key) {
        writeRaw('[');
    }

    /**
     * Opens an array without a preceding key.  Used only by other parts of the
     * library; not exercised by the current tests.
     */
    public void openArray() {
        writeRaw('[');
    }

    /**
     * Writes a raw character (or string) to the underlying buffer using UTF‑8
     * encoding.
     *
     * @param c the character to write
     * @throws BufferOverflowException if there is insufficient space
     */
//     public void writeRaw(char c) {
//         byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
//         ensureCapacity(bytes.length);
//         buffer.put(bytes);
//     }

    /**
     * Writes a raw {@link String} to the buffer using UTF‑8 encoding.
     *
     * @param s the string to write
     * @throws BufferOverflowException if there is insufficient space
     */
    public void writeRaw(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        ensureCapacity(bytes.length);
        buffer.put(bytes);
    }

    /**
     * Returns the bytes written so far and resets the buffer for potential
     * reuse.  The returned array contains exactly the written JSON fragment.
     *
     * @return a byte array with the JSON output
     */
    public byte[] flush() {
        buffer.flip();
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        buffer.clear();
        return result;
    }

    /**
     * Ensures that the buffer has enough remaining space for {@code needed}
     * bytes.  If not, the underlying {@link ByteBuffer} will throw a
     * {@link BufferOverflowException} when a put operation exceeds its limit.
     *
     * @param needed the number of bytes that will be written
     */
    private void ensureCapacity(int needed) {
        if (buffer == null) {
            throw new NullPointerException("buffer is null");
        }
        if (buffer.remaining() < needed) {
            throw new BufferOverflowException();
        }
    }

    public void openObject(String key) {
        writeRaw('{');
    }

    public void openObject() {
        writeRaw('{');
    }

    public void writeNumberValue(String key, long value) {
        writeRaw(key);
        writeRaw(':');
        writeRaw(Long.toString(value));
    }

    /**
     * Verifies that {@code openArray(String)} writes the supplied string,
     * an entry separator and finally the opening array token '['.
     */
    @Test
    void openArray_writesStringSeparatorAndOpenBracket() {
        // GIVEN
        String key = "myKey";
        // WHEN
        directJson.openArray(key);
        byte[] output = directJson.flush();
        // THEN
        assertEquals((byte) '[', output[output.length - 1], "The last byte should be the opening array token '['");
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        int keyPos = indexOf(output, keyBytes);
        assertTrue(keyPos >= 0, "The output should contain the provided key string bytes");
        assertTrue(keyPos < output.length - 1, "The key bytes must be positioned before the opening '[' token");
    }

    @ParameterizedTest(name = "openArray({0}) → {1}")
    @MethodSource("basicFunctionalityProvider")
    void openArray_writesExpectedBytes(ArgumentsHolder holder) {
        // GIVEN
        String key = holder.input;
        // WHEN
        directJson.openArray(key);
        byte[] output = directJson.flush();
        // THEN
        String actual = new String(output, StandardCharsets.UTF_8);
        assertEquals(holder.expected, actual, () -> "Output should match expected JSON fragment");
    }

    /* --------------------------------------------------------------
     *  Null argument – expect NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void openArray_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> directJson.openArray(null), "Passing null should raise NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Two successive calls – verify concatenation without commas.
     * -------------------------------------------------------------- */
    @Test
    void openArray_calledTwice_concatenatesWithoutComma() {
        // GIVEN
        String first = "\"first\"";
        String second = "\"second\"";
        // WHEN
        directJson.openArray(first);
        directJson.openArray(second);
        byte[] output = directJson.flush();
        // THEN
        String expected = "\"first\":[\"second\":[";
        String actual = new String(output, StandardCharsets.UTF_8);
        assertEquals(expected, actual, "Two successive calls should produce back‑to‑back key/colon/[' sequences");
    }

    /* --------------------------------------------------------------
     *  Uninitialised internal buffer – expect NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void openArray_bufferNeverAllocated_throwsNPE() throws Exception {
        setPrivateBuffer(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.openArray("\"key\""), "Calling openArray with a null internal buffer should raise NPE");
    }

    /* --------------------------------------------------------------
     *  Insufficient buffer capacity – expect BufferOverflowException.
     * -------------------------------------------------------------- */
    @Test
    void openArray_insufficientCapacity_throwsBufferOverflow() throws Exception {
        ByteBuffer tiny = ByteBuffer.allocate(5);
        setPrivateBuffer(directJson, tiny);
        assertThrows(BufferOverflowException.class, () -> directJson.openArray("\"abc\""), "When the buffer is too small a BufferOverflowException must be thrown");
    }

    /* --------------------------------------------------------------
     *  Invalid surrogate pair – expect IllegalArgumentException.
     * -------------------------------------------------------------- */
    @Test
    void openArray_invalidSurrogate_throwsIllegalArgument() {
        String badKey = "\"\uD800\"";
        assertThrows(IllegalArgumentException.class, () -> directJson.openArray(badKey), "An isolated surrogate should cause IllegalArgumentException");
    }
}
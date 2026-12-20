package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_openArray_2_Test {

    private DirectJson directJson;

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
        return Stream.of(new ArgumentsHolder("\"name\"", "\"name\":["), new ArgumentsHolder("\"\"", "\"\":["), new ArgumentsHolder("\"first name\"", "\"first name\":["), // escaped quotes
        new ArgumentsHolder("\"\\\"quote\\\"\"", "\"\\\"quote\\\"\"["), new ArgumentsHolder("\"ключ\"", "\"ключ\":["), new ArgumentsHolder("\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\"", "\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\":["));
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
        // 1. The final byte must be the opening array character '[' (ASCII 91).
        assertEquals((byte) '[', output[output.length - 1], "The last byte should be the opening array token '['");
        // 2. The supplied key must appear somewhere before the final '['.
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        int keyPos = indexOf(output, keyBytes);
        assertTrue(keyPos >= 0, "The output should contain the provided key string bytes");
        // 3. The key must appear before the final '[' character.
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
        // Ensure the private buffer field is explicitly set to null.
        setPrivateBuffer(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.openArray("\"key\""), "Calling openArray with a null internal buffer should raise NPE");
    }

    /* --------------------------------------------------------------
     *  Insufficient buffer capacity – expect BufferOverflowException.
     * -------------------------------------------------------------- */
    @Test
    void openArray_insufficientCapacity_throwsBufferOverflow() throws Exception {
        // Allocate a tiny buffer that cannot hold the full output.
        // deliberately too small
        ByteBuffer tiny = ByteBuffer.allocate(5);
        setPrivateBuffer(directJson, tiny);
        assertThrows(BufferOverflowException.class, () -> directJson.openArray("\"abc\""), "When the buffer is too small a BufferOverflowException must be thrown");
    }

    /* --------------------------------------------------------------
     *  Invalid surrogate pair – expect IllegalArgumentException.
     * -------------------------------------------------------------- */
    @Test
    void openArray_invalidSurrogate_throwsIllegalArgument() {
        // Isolated high surrogate character.
        String badKey = "\"\uD800\"";
        assertThrows(IllegalArgumentException.class, () -> directJson.openArray(badKey), "An isolated surrogate should cause IllegalArgumentException");
    }
}

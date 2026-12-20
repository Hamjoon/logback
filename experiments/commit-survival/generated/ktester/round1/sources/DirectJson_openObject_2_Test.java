package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

class DirectJson_openObject_2_Test {

    private DirectJson directJson;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final String input;

        final String expectedPrefix;

        ArgumentsHolder(String input, String expectedPrefix) {
            this.input = input;
            this.expectedPrefix = expectedPrefix;
        }

        @Override
        public String toString() {
            return input;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        directJson = null;
    }

    /* --------------------------------------------------------------
     *  Normal and empty‑string cases (parameterized)
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> nonNullStringProvider() {
        return Stream.of(new ArgumentsHolder("name", "\"name\":{"), // empty key should still produce quoted empty string
        new ArgumentsHolder("", "\"\":{"));
    }

    /**
     * Uses reflection to replace the private {@code buffer} field of a {@link DirectJson}
     * instance with the supplied {@link ByteBuffer}.
     */
    private static void setInternalBuffer(DirectJson target, ByteBuffer newBuffer) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(target, newBuffer);
    }

    @Test
    void openObject_writesKeySeparatorAndOpeningBrace() {
        // GIVEN
        String key = "myKey";
        // WHEN
        directJson.openObject(key);
        byte[] resultBytes = directJson.flush();
        String jsonFragment = new String(resultBytes, StandardCharsets.UTF_8);
        // THEN
        // Expected pattern: "myKey":{
        // The key should be quoted, followed by a colon and the opening brace.
        String expectedPrefix = "\"" + key + "\":{";
        assertTrue(jsonFragment.startsWith(expectedPrefix), () -> "Expected JSON fragment to start with " + expectedPrefix + " but was: " + jsonFragment);
        // Also ensure the very last character written is the opening brace.
        assertEquals('{', jsonFragment.charAt(jsonFragment.length() - 1), () -> "The last character should be the opening brace '{'.");
    }

    @ParameterizedTest(name = "openObject with non‑null string \"{0}\"")
    @MethodSource("nonNullStringProvider")
    void openObject_withNonNullString_writesCorrectBytes(ArgumentsHolder args) {
        // GIVEN
        String key = args.input;
        // WHEN
        directJson.openObject(key);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        // THEN
        assertTrue(json.startsWith(args.expectedPrefix), () -> "Expected JSON to start with " + args.expectedPrefix + " but was: " + json);
        assertEquals('{', json.charAt(json.length() - 1), "The last character must be the opening brace '{'.");
    }

    /* --------------------------------------------------------------
     *  Null key – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void openObject_withNullString_throwsNullPointerException() {
        // GIVEN
        String key = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> directJson.openObject(key), "Passing null should propagate a NullPointerException from writeString.");
    }

    /* --------------------------------------------------------------
     *  Special characters – verify proper escaping
     * -------------------------------------------------------------- */
    @Test
    void openObject_withSpecialCharacters_escapesCorrectly() {
        // GIVEN
        String key = "key\"with\\escape";
        // WHEN
        directJson.openObject(key);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        // THEN
        // The expected escaped representation inside JSON string:
        String escapedKey = "\"key\\\"with\\\\escape\"";
        String expectedPrefix = escapedKey + ":{";
        assertTrue(json.startsWith(expectedPrefix), () -> "Expected escaped key prefix " + expectedPrefix + " but got: " + json);
        assertEquals('{', json.charAt(json.length() - 1));
    }

    @Test
    void openObject_withControlCharacters_escapesCorrectly() {
        // GIVEN
        String key = "newline\ntab\t";
        // WHEN
        directJson.openObject(key);
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        // THEN
        // Control characters should be escaped as \n and \t inside the JSON string.
        String escapedKey = "\"newline\\ntab\\t\"";
        String expectedPrefix = escapedKey + ":{";
        assertTrue(json.startsWith(expectedPrefix), () -> "Expected escaped control‑character key prefix " + expectedPrefix + " but got: " + json);
        assertEquals('{', json.charAt(json.length() - 1));
    }

    /* --------------------------------------------------------------
     *  Buffer overflow scenarios – use reflection to inject a tiny buffer
     * -------------------------------------------------------------- */
    @Test
    void openObject_bufferOverflow_dueToTinyCapacity_throwsBufferOverflowException() throws Exception {
        // GIVEN: a DirectJson with a ByteBuffer of capacity 1 (far too small)
        ByteBuffer tinyBuffer = ByteBuffer.allocate(1);
        setInternalBuffer(directJson, tinyBuffer);
        // WHEN / THEN
        assertThrows(BufferOverflowException.class, () -> directJson.openObject("a"), "With a 1‑byte buffer the call should overflow when writing the key, ':' and '{'.");
    }

    @Test
    void openObject_bufferOverflow_whenBufferAlreadyFull_throwsBufferOverflowException() throws Exception {
        // GIVEN: a buffer of capacity 10 already filled to its limit
        ByteBuffer fullBuffer = ByteBuffer.allocate(10);
        // Fill with dummy data
        for (int i = 0; i < 10; i++) {
            fullBuffer.put((byte) 'x');
        }
        // Position is now at limit; further puts will overflow
        setInternalBuffer(directJson, fullBuffer);
        // WHEN / THEN
        assertThrows(BufferOverflowException.class, () -> directJson.openObject("veryLongKeyThatFillsBuffer"), "When the internal buffer is already full, any additional write (including the opening brace) must throw BufferOverflowException.");
    }
}

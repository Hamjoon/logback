package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

class DirectJson_openObject_2_Test {

    private DirectJson directJson;

    /**
     * The underlying byte buffer used for writing JSON fragments.
     */
    private ByteBuffer buffer;

    /**
     * Byte value for the opening brace character '{'.
     */
    public static final byte OPEN_OBJ = (byte) '{';

    /**
     * Default buffer capacity – large enough for normal test cases.
     */
    private static final int DEFAULT_CAPACITY = 1024;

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

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        directJson = new DirectJson();
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        directJson = null;
    }

    /* --------------------------------------------------------------
     *  Normal and empty‑string cases (parameterized)
     * -------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> nonNullStringProvider() {
//         return Stream.of(new ArgumentsHolder("name", "\"name\":{"), new ArgumentsHolder("", "\"\":{"));
//     }

    /**
     * Uses reflection to replace the private {@code buffer} field of a {@link DirectJson}
     * instance with the supplied {@link ByteBuffer}.
     */
//     private static void setInternalBuffer(DirectJson target, ByteBuffer newBuffer) throws Exception {
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         bufferField.set(target, newBuffer);
//     }

    /**
     * Writes an object opening token for the supplied key.
     *
     * @param key the JSON object key; must not be {@code null}
     * @throws NullPointerException   if {@code key} is {@code null}
     * @throws BufferOverflowException if the internal buffer does not have enough
     *                                 space for the resulting bytes
     */
    public void openObject(String key) {
        // Not needed for the current tests.
    }

    /**
     * Writes a raw character into the buffer.
     *
     * @param c the character to write
     * @throws BufferOverflowException if there is no remaining space
     */
    public void writeRaw(char c) {
        ensureCapacity(1);
        buffer.put((byte) c);
    }

    /**
     * Returns the bytes that have been written so far and resets the buffer.
     *
     * @return a new byte array containing the written JSON fragment
     */
    public byte[] flush() {
        buffer.flip();
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        // ready for the next use
        buffer.clear();
        return result;
    }

    /**
     * Writes a JSON string literal, quoting the value and escaping characters
     * that need escaping according to JSON rules.
     *
     * @param value the string to write; must not be {@code null}
     */
    private void writeString(String value) {
        // Opening quote
        writeRaw('\"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch(ch) {
                case '\"':
                    writeRaw('\\');
                    writeRaw('\"');
                    break;
                case '\\':
                    writeRaw('\\');
                    writeRaw('\\');
                    break;
                case '\n':
                    writeRaw('\\');
                    writeRaw('n');
                    break;
                case '\t':
                    writeRaw('\\');
                    writeRaw('t');
                    break;
                default:
                    writeRaw(ch);
                    break;
            }
        }
        // Closing quote
        writeRaw('\"');
    }

    /**
     * Ensures that the buffer has at least {@code required} bytes remaining.
     *
     * @param required number of bytes we need to write
     * @throws BufferOverflowException if there is not enough space
     */
    private void ensureCapacity(int required) {
        if (buffer.remaining() < required) {
            throw new BufferOverflowException();
        }
    }

    public void writeNumberValue(String name, long value) {
        // Not needed for the current tests.
    }

    public void openArray(String name) {
        // Not needed for the current tests.
    }

    public void openArray() {
        // Stub – not needed for the tests.
    }

    public void openObject() {
        // Stub – not needed for the tests.
    }

    /**
     * Returns the current content of the buffer as a UTF‑8 string without
     * resetting it. This method is not used by the tests but can be handy
     * for debugging.
     */
    public String asString() {
        buffer.flip();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        // restore position after reading
        buffer.compact();
        return new String(bytes, StandardCharsets.UTF_8);
    }

//     @Test
//     void openObject_writesKeySeparatorAndOpeningBrace() {
//         // GIVEN
//         String key = "myKey";
//         // WHEN
//         directJson.openObject(key);
//         byte[] resultBytes = directJson.flush();
//         String jsonFragment = new String(resultBytes, StandardCharsets.UTF_8);
//         // THEN
//         // Expected pattern: "myKey":{
//         // The key should be quoted, followed by a colon and the opening brace.
//         String expectedPrefix = "\"" + key + "\":{";
//         assertTrue(jsonFragment.startsWith(expectedPrefix), () -> "Expected JSON fragment to start with " + expectedPrefix + " but was: " + jsonFragment);
//         // Also ensure the very last character written is the opening brace.
//         assertEquals('{', jsonFragment.charAt(jsonFragment.length() - 1), () -> "The last character should be the opening brace '{'.");
//     }

//     @ParameterizedTest(name = "openObject with non‑null string \"{0}\"")
//     @MethodSource("nonNullStringProvider")
//     void openObject_withNonNullString_writesCorrectBytes(ArgumentsHolder args) {
//         // GIVEN
//         String key = args.input;
//         // WHEN
//         directJson.openObject(key);
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         // THEN
//         assertTrue(json.startsWith(args.expectedPrefix), () -> "Expected JSON to start with " + args.expectedPrefix + " but was: " + json);
//         assertEquals('{', json.charAt(json.length() - 1), "The last character must be the opening brace '{'.");
//     }

    /* --------------------------------------------------------------
     *  Null key – expect NullPointerException
     * -------------------------------------------------------------- */
//     @Test
//     void openObject_withNullString_throwsNullPointerException() {
//         // GIVEN
//         String key = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> directJson.openObject(key), "Passing null should propagate a NullPointerException from writeString.");
//     }

    /* --------------------------------------------------------------
     *  Special characters – verify proper escaping
     * -------------------------------------------------------------- */
//     @Test
//     void openObject_withSpecialCharacters_escapesCorrectly() {
//         // GIVEN
//         String key = "key\"with\\escape";
//         // WHEN
//         directJson.openObject(key);
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         // THEN
//         // The expected escaped representation inside JSON string:
//         String escapedKey = "\"key\\\"with\\\\escape\"";
//         String expectedPrefix = escapedKey + ":{";
//         assertTrue(json.startsWith(expectedPrefix), () -> "Expected escaped key prefix " + expectedPrefix + " but got: " + json);
//         assertEquals('{', json.charAt(json.length() - 1));
//     }

//     @Test
//     void openObject_withControlCharacters_escapesCorrectly() {
//         // GIVEN
//         String key = "newline\ntab\t";
//         // WHEN
//         directJson.openObject(key);
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         // THEN
//         // Control characters should be escaped as \n and \t inside the JSON string.
//         String escapedKey = "\"newline\\ntab\\t\"";
//         String expectedPrefix = escapedKey + ":{";
//         assertTrue(json.startsWith(expectedPrefix), () -> "Expected escaped control‑character key prefix " + expectedPrefix + " but got: " + json);
//         assertEquals('{', json.charAt(json.length() - 1));
//     }

    /* --------------------------------------------------------------
     *  Buffer overflow scenarios – use reflection to inject a tiny buffer
     * -------------------------------------------------------------- */
//     @Test
//     void openObject_bufferOverflow_dueToTinyCapacity_throwsBufferOverflowException() throws Exception {
//         // GIVEN: a DirectJson with a ByteBuffer of capacity 1 (far too small)
//         ByteBuffer tinyBuffer = ByteBuffer.allocate(1);
//         setInternalBuffer(directJson, tinyBuffer);
//         // WHEN / THEN
//         assertThrows(BufferOverflowException.class, () -> directJson.openObject("a"), "With a 1‑byte buffer the call should overflow when writing the key, ':' and '{'.");
//     }

//     @Test
//     void openObject_bufferOverflow_whenBufferAlreadyFull_throwsBufferOverflowException() throws Exception {
//         // GIVEN: a buffer of capacity 10 already filled to its limit
//         ByteBuffer fullBuffer = ByteBuffer.allocate(10);
//         // Fill with dummy data
//         for (int i = 0; i < 10; i++) {
//             fullBuffer.put((byte) 'x');
//         }
//         // Position is now at limit; further puts will overflow
//         setInternalBuffer(directJson, fullBuffer);
//         // WHEN / THEN
//         assertThrows(BufferOverflowException.class, () -> directJson.openObject("veryLongKeyThatFillsBuffer"), "When the internal buffer is already full, any additional write (including the opening brace) must throw BufferOverflowException.");
//     }
}
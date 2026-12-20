package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class DirectJson_writeString_Test {

    private DirectJson directJson;

    /**
     * Byte value for the double‑quote character (").
     */
    static final byte QUOTE = '"';

    /**
     * Byte value for the key/value separator (':').  Not used by the tests
     *  but kept for API compatibility.
     */
    static final byte KV_SEP = ':';

    /**
     * The underlying buffer that receives the JSON bytes.
     */
    ByteBuffer buffer;

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with its own direct buffer.
        directJson = new DirectJson();
    }

    /**
     * Sets the private {@code buffer} field of a {@link DirectJson} instance.
     *
     * @param instance the DirectJson object whose buffer should be replaced
     * @param buffer   the ByteBuffer to inject (may be {@code null})
     */
//     private static void injectBuffer(DirectJson instance, ByteBuffer buffer) {
//         try {
//             Field bufferField = DirectJson.class.getDeclaredField("buffer");
//             bufferField.setAccessible(true);
//             bufferField.set(instance, buffer);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException("Failed to inject buffer via reflection", e);
//         }
//     }

    /**
     * Supplies normal‑operation test data.
     *
     * @return a stream of arguments: the raw string and a short description
     */
//     private static Stream<Arguments> normalStringProvider() {
//         return Stream.of(Arguments.of("abc", "Writes a simple non‑empty string."), Arguments.of("", "Writes an empty string."), Arguments.of("Hello, World!", "Writes a longer string containing spaces and punctuation."));
//     }

    /**
     * Writes a JSON string value surrounded by double quotes and terminated
     * with a comma (the JSON entry separator).
     *
     * @param s the string to write; must not be {@code null}
     * @throws NullPointerException   if {@code s} is {@code null} or the internal
     *                                 buffer has not been initialised
     * @throws IllegalStateException  if the buffer does not have enough
     *                                 remaining space to hold the result
     */
    public void writeString(String s) {
        if (s == null) {
            throw new NullPointerException("String argument is null");
        }
        // Required bytes: opening quote + characters + closing quote + comma
        int needed = s.length() + 3;
        ensureCapacity(needed);
        // opening quote
        writeQuote();
        for (int i = 0; i < s.length(); i++) {
            // string content
            writeRaw(s.charAt(i));
        }
        // closing quote
        writeQuote();
        // trailing comma
        writeRaw(',');
    }

    /**
     * Flushes the current contents of the buffer and returns them as a byte
     * array. The buffer is cleared afterwards so that the instance can be reused.
     *
     * @return a freshly allocated byte array containing the written data
     */
    public byte[] flush() {
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        // prepare for reading
        buffer.flip();
        byte[] result = new byte[buffer.limit()];
        buffer.get(result);
        // ready for next write
        buffer.clear();
        return result;
    }

    /**
     * Writes the JSON quote character (").
     */
    public void writeQuote() {
        writeRaw((char) QUOTE);
    }

    /**
     * Writes a single character as a single byte using the US‑ASCII charset.
     *
     * @param c the character to write
     */
    public void writeRaw(char c) {
        ensureCapacity(1);
        buffer.put((byte) c);
    }

    /**
     * Stub for completeness – not used by the current test suite.
     */
    public void writeNull() {
        // Implementation omitted – not required for the tests.
    }

    /**
     * Stub for completeness – not used by the current test suite.
     */
    public void writeNumber(long n) {
        // Implementation omitted – not required for the tests.
    }

    /**
     * Stub for completeness – not used by the current test suite.
     */
    public void writeBoolean(boolean b) {
        // Implementation omitted – not required for the tests.
    }

    /**
     * Stub for completeness – not used by the current test suite.
     */
    public void openObject() {
        // Implementation omitted – not required for the tests.
    }

    /**
     * Stub for completeness – not used by the current test suite.
     */
    public void openObject(String name) {
        // Implementation omitted – not required for the tests.
    }

    /**
     * Ensures that the internal buffer is non‑null and has at least the requested
     * amount of remaining space.
     *
     * @param needed the number of bytes that must be available
     * @throws NullPointerException   if the buffer reference is {@code null}
     * @throws IllegalStateException  if {@code needed} bytes are not available
     */
    private void ensureCapacity(int needed) {
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        if (buffer.remaining() < needed) {
            throw new IllegalStateException("Insufficient buffer space: need " + needed + " bytes, but only " + buffer.remaining() + " remain");
        }
    }

//     @Test
//     @DisplayName("writeString should produce a quoted string followed by a comma")
//     void writeString_writesQuotedStringAndComma() {
//         // GIVEN
//         String input = "hello";
//         // WHEN
//         directJson.writeString(input);
//         byte[] actual = directJson.flush();
//         // THEN
//         // Expected JSON fragment: "hello",
//         byte[] expected = ("\"" + input + "\",").getBytes(StandardCharsets.US_ASCII);
//         assertArrayEquals(expected, actual, "The byte representation of the written string is not as expected.");
//     }

//     @Test
//     @DisplayName("writeString should correctly handle an empty string")
//     void writeString_emptyString() {
//         // GIVEN
//         String input = "";
//         // WHEN
//         directJson.writeString(input);
//         byte[] actual = directJson.flush();
//         // THEN
//         // Expected JSON fragment: "",
//         byte[] expected = ("\"\"" + ",").getBytes(StandardCharsets.US_ASCII);
//         assertArrayEquals(expected, actual, "Empty string should be written as \"\", followed by a comma.");
//     }

//     @Test
//     @DisplayName("writeString should throw NullPointerException when argument is null")
//     void writeString_nullArgument() {
//         // GIVEN
//         String input = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> directJson.writeString(input), "Passing null to writeString should result in NullPointerException.");
//     }

    /**
     * Parameterised test for the normal operation of {@code writeString}.
     * The expected byte sequence is built by surrounding the input with quotes
     * and appending a comma (the JSON entry separator).
     */
//     @ParameterizedTest(name = "[{index}] writeString(''{0}'' )")
//     @MethodSource("normalStringProvider")
//     @DisplayName("writeString - normal operation")
//     void writeString_normalOperation(String input, String description) {
//         // GIVEN
//         // (input already prepared by the provider)
//         // WHEN
//         directJson.writeString(input);
//         byte[] actual = directJson.flush();
//         // THEN
//         // Expected JSON fragment: "<input>", (quote, content, quote, comma)
//         String expectedString = "\"" + input + "\",";
//         byte[] expected = expectedString.getBytes(StandardCharsets.US_ASCII);
//         assertArrayEquals(expected, actual, () -> "Failed for case: " + description);
//     }

//     @Test
//     @DisplayName("writeString should throw NullPointerException when internal buffer is uninitialised")
//     void writeString_uninitialisedBuffer() {
//         // GIVEN
//         // Force the internal buffer to be null (simulating a broken DirectJson instance)
//         injectBuffer(directJson, null);
//         String input = "test";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> directJson.writeString(input), "Calling writeString with a null internal buffer should throw NullPointerException.");
//     }

//     @Test
//     @DisplayName("writeString should throw IllegalStateException when buffer space is insufficient")
//     void writeString_insufficientBufferSpace() {
//         // GIVEN
//         // Allocate a tiny buffer that cannot hold the required bytes.
//         // Required size = str.length() + 3 (quotes + comma). For "exceeds" (7 chars) we need 10 bytes.
//         ByteBuffer tinyBuffer = ByteBuffer.allocate(5);
//         injectBuffer(directJson, tinyBuffer);
//         String input = "exceeds";
//         // WHEN / THEN
//         assertThrows(IllegalStateException.class, () -> directJson.writeString(input), "When the buffer does not have enough space, writeString should throw IllegalStateException.");
//     }
}
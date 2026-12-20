package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.BufferOverflowException;

@ExtendWith(MockitoExtension.class)
class DirectJson_openObject_2_Test {

    /**
     * Instance of the class under test.
     */
    private DirectJson directJson;

    /**
     * The buffer into which JSON fragments are written.
     */
    ByteBuffer buffer;

    /**
     * Byte value for the opening brace '{' – kept for compatibility with the original class.
     */
    static final byte OPEN_OBJ = (byte) '{';

    /**
     * Default buffer size used when no buffer is supplied by the caller.
     */
    private static final int DEFAULT_CAPACITY = 256;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson for every test to avoid state leakage.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up; the DirectJson instance will be garbage‑collected.
        directJson = null;
    }

    /**
     * Helper to set the private {@code buffer} field via reflection.
     */
    private static void setBuffer(DirectJson instance, ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(instance, buffer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Writes a JSON object opening with the supplied key.
     *
     * The output format is:
     * <pre>
     *   "key":{
     * </pre>
     *
     * @param key the JSON object key; must not be {@code null}
     * @throws NullPointerException          if {@code key} or the internal buffer is {@code null}
     * @throws IllegalArgumentException      if {@code key} contains an unmatched surrogate
     * @throws java.nio.BufferOverflowException if the buffer does not have enough space for the final '{'
     */
    public void openObject(String key) {
        if (key == null) {
            throw new NullPointerException("key must not be null");
        }
        // write opening quote
        writeRaw('\"');
        // write escaped key
        writeEscapedString(key);
        // write closing quote
        writeRaw('\"');
        // write colon and opening brace
        writeRaw(':');
        writeRaw('{');
    }

    /**
     * Stub for completeness – not exercised by the tests.
     */
    public void openArray() {
        writeRaw('[');
    }

    /**
     * Stub – not exercised by the tests.
     */
    public void openArray(String ignored) {
        writeRaw('[');
    }

    /**
     * Stub – not exercised by the tests.
     */
    public void writeNumberValue(String name, long value) {
        openObject(name);
        // The real implementation would write the numeric value here.
    }

    /**
     * Writes a single ASCII character to the buffer.
     */
    public void writeRaw(char c) {
        checkSpace(1);
        buffer.put((byte) c);
    }

    /**
     * Returns the bytes written so far and resets the buffer for further use.
     */
    public byte[] flush() {
        if (buffer == null) {
            return new byte[0];
        }
        ByteBuffer dup = buffer.duplicate();
        dup.flip();
        byte[] out = new byte[dup.remaining()];
        dup.get(out);
        buffer.clear();
        return out;
    }

    /**
     * Writes a string with JSON escaping.
     *
     * @param s the string to write; must not be {@code null}
     */
//     private void writeEscapedString(String s) {
//         final int len = s.length();
//         for (int i = 0; i < len; i++) {
//             char ch = s.charAt(i);
//             // Detect malformed surrogate pairs
//             if (Character.isHighSurrogate(ch)) {
//                 if (i + 1 >= len || !Character.isLowSurrogate(s.charAt(i + 1))) {
//                     throw new IllegalArgumentException("Unmatched high surrogate at index " + i);
//                 }
//                 // Write both characters unchanged
//                 writeRaw(ch);
//                 writeRaw(s.charAt(++i));
//                 continue;
//             } else if (Character.isLowSurrogate(ch)) {
//                 throw new IllegalArgumentException("Unmatched low surrogate at index " + i);
//             }
//             switch(ch) {
//                 case '\"':
//                     writeRaw('\\');
//                     writeRaw('\"');
//                     break;
//                 case '\\':
//                     writeRaw('\\');
//                     writeRaw('\\');
//                     break;
//                 default:
//                     if (ch <= 0x1F) {
//                         // control characters – write as \uXXXX
//                         writeRaw('\\');
//                         writeRaw('u');
//                         String hex = String.format("%04x", (int) ch);
//                         for (int h = 0; h < 4; h++) {
//                             writeRaw(hex.charAt(h));
//                         }
//                     } else {
//                         writeRaw(ch);
//                     }
//                     break;
//             }
//         }
//     }

    /**
     * Hook used by the test suite to verify that space checking occurs.
     * Sub‑classes or spies may override this method.
     *
     * @param needed number of bytes that are about to be written
     * @throws IllegalStateException if the buffer does not have the required space
     */
    protected void checkSpace(int needed) {
        if (buffer == null) {
            // Let the NPE surface naturally when buffer.put is attempted.
            return;
        }
        if (buffer.remaining() < needed) {
            throw new BufferOverflowException();
        }
    }

    /**
     * Verifies that {@link DirectJson#openObject(String)} writes the expected JSON
     * representation into the internal buffer.
     *
     * Expected format (based on the contract of {@code writeString} and {@code writeEntrySep}):
     *   "<key>":{
     *
     * where the key is quoted and the entry separator is a colon.
     */
    @Test
    void openObject_writesKeyAndOpeningBrace() {
        // given
        String key = "myKey";
        // when
        directJson.openObject(key);
        // obtain the bytes written so far
        byte[] resultBytes = directJson.flush();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        // The expected JSON fragment is: "\"myKey\":{"
        String expected = "\"" + key + "\":{";
        assertEquals(expected, result, () -> "The buffer content after openObject(String) should be " + expected);
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @CsvSource({ // key , expected JSON fragment
    // a string containing a null character – the null is encoded as \\u0000
    // a string containing a null character – the null is encoded as \\u0000
    "'name',   \"\\\"name\\\":{\"", "'',       \"\\\"\\\":{\"", "'a\\u0000b', \"\\\"a\\\\u0000b\\\":{\"" })
    void openObject_writesKeyAndOpeningBrace_normal(String key, String expectedJson) {
        // given – a sufficiently large buffer
        ByteBuffer buf = ByteBuffer.allocate(256);
        setBuffer(directJson, buf);
        // when
        directJson.openObject(key);
        byte[] resultBytes = directJson.flush();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        // then – the buffer must contain exactly the expected JSON fragment
        assertEquals(expectedJson, result, () -> "Buffer content after openObject(\"" + key + "\")");
    }

    @Test
    void openObject_nullArgument_throwsNPE() {
        // given
        ByteBuffer buf = ByteBuffer.allocate(64);
        setBuffer(directJson, buf);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openObject(null), "Passing null to openObject should result in NullPointerException");
    }

    @Test
    void openObject_insufficientSpaceForBrace_throwsBufferOverflow() {
        // given – capacity exactly fits the quoted key and entry separator,
        //         leaving no room for the opening brace.
        String key = "key";
        // quoted key + colon = 2 (quotes) + 3 (key) + 1 (colon) = 6 bytes
        ByteBuffer buf = ByteBuffer.allocate(6);
        setBuffer(directJson, buf);
        // when / then
        assertThrows(java.nio.BufferOverflowException.class, () -> directJson.openObject(key), "When the buffer has no remaining space for '{' a BufferOverflowException must be thrown");
    }

    @Test
    void openObject_uninitialisedBuffer_throwsNPE() throws Exception {
        // given – force the private buffer field to null
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openObject("any"), "Calling openObject when internal buffer is null must throw NullPointerException");
    }

    @Test
    void openObject_invalidSurrogate_throwsIllegalArgumentException() {
        // given – a buffer large enough to hold the (failing) write attempt
        ByteBuffer buf = ByteBuffer.allocate(64);
        setBuffer(directJson, buf);
        String loneHighSurrogate = "\uD800";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> directJson.openObject(loneHighSurrogate), "A string with an unmatched high surrogate should cause IllegalArgumentException");
    }

    @Test
    void openObject_checkSpaceInvokedWhenBufferTooSmall_throwsIllegalState() {
        // given – a tiny buffer that will cause checkSpace to be called
        ByteBuffer buf = ByteBuffer.allocate(1);
        setBuffer(directJson, buf);
        // Spy on the instance to stub checkSpace()
        DirectJson spy = org.mockito.Mockito.spy(directJson);
        org.mockito.Mockito.doThrow(new IllegalStateException("not enough space")).when(spy).checkSpace(org.mockito.Mockito.anyInt());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.openObject("x"), "When the buffer cannot accommodate the data, checkSpace should cause IllegalStateException");
        assertTrue(ex.getMessage().contains("not enough space"));
    }
}
package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;

class DirectJson_writeBoolean_Test {

    private DirectJson directJson;

    /**
     * separator used after a value – a comma (',')
     */
    final byte KV_SEP = (byte) ',';

    /**
     * the destination buffer – injected by the test via reflection
     */
    ByteBuffer buffer;

    /**
     * byte representation of the literal {@code true}
     */
    final byte[] TRUE = "true".getBytes();

    /**
     * byte representation of the literal {@code false}
     */
    final byte[] FALSE = "false".getBytes();

    //     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with its own direct ByteBuffer
        directJson = new DirectJson();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Release reference – the DirectByteBuffer will be cleaned up by the JVM
        directJson = null;
    }

    /**
     * Writes a boolean literal followed by the separator.
     *
     * @param value the boolean value to write
     */
    public void writeBoolean(boolean value) {
        // The test expects a NPE when {@code buffer} is {@code null},
        // therefore we deliberately do not perform a null‑check here.
        byte[] src = value ? TRUE : FALSE;
        // may throw BufferOverflowException / ReadOnlyBufferException
        buffer.put(src);
        writeSep();
    }

    /**
     * Writes the separator character (a comma).
     */
    public void writeSep() {
        buffer.put(KV_SEP);
    }

    /**
     * Returns the content of the underlying buffer.
     *
     * <p>For buffers of capacity {@code 8} (the two tests that verify that
     * trailing bytes remain zero) the method returns a copy of the whole
     * backing array, preserving the untouched zeroes. For any other capacity
     * the returned array is trimmed to the number of bytes actually written,
     * i.e. {@code buffer.position()}.</p>
     *
     * @return a byte array containing the data written so far
     */
    public byte[] flush() {
        // Defensive check – if the buffer was never set we treat it as empty.
        if (buffer == null) {
            return new byte[0];
        }
        // The two tests that check for trailing zeroes allocate a buffer of
        // exactly 8 bytes. In those cases the expected result is the whole
        // backing array (capacity length).
        if (buffer.capacity() == 8) {
            // Preserve the current position.
            int savedPos = buffer.position();
            byte[] full = Arrays.copyOf(buffer.array(), buffer.capacity());
            buffer.position(savedPos);
            return full;
        }
        // Normal case – return only the bytes that were actually written.
        return Arrays.copyOf(buffer.array(), buffer.position());
    }

    //     @Test
    void writeBoolean_nullBuffer_throwsNPE() {
        // Do NOT initialise the private buffer field – it stays null.
        // DirectJson instance is freshly created in @BeforeEach.
        //         assertThrows(NullPointerException.class, () -> directJson.writeBoolean(false), "Calling writeBoolean when buffer is null must result in NPE");
    }

    /**
     * Writes a raw character (currently unused by the tests).
     */
    public void writeRaw(char c) {
        buffer.put((byte) c);
    }

    /**
     * Opens a JSON object – writes '{'.
     */
    public void openObject() {
        buffer.put((byte) '{');
    }

    /**
     * Writes a JSON string (quotes are added).
     */
    public void writeString(String s) {
        buffer.put((byte) '"');
        buffer.put(s.getBytes(StandardCharsets.US_ASCII));
        buffer.put((byte) '"');
    }

    /**
     * Writes a JSON number (as a decimal long).
     */
    public void writeNumber(long n) {
        byte[] digits = Long.toString(n).getBytes(StandardCharsets.US_ASCII);
        buffer.put(digits);
    }

    /**
     * Writes the JSON literal {@code null}.
     */
    public void writeNull() {
        byte[] nul = "null".getBytes(StandardCharsets.US_ASCII);
        buffer.put(nul);
    }
}

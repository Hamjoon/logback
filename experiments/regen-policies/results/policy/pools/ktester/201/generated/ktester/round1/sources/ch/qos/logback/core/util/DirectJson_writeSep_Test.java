package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;
import java.nio.ReadOnlyBufferException;

class DirectJson_writeSep_Test {

    private DirectJson directJson;

    /**
     * The byte used as a separator (a comma).
     */
    private static final byte KV_SEP = (byte) ',';

    /**
     * The buffer into which JSON bytes are written.
     */
    private ByteBuffer buffer;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for every test
        directJson = new DirectJson();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the reference – the underlying direct ByteBuffer will be
        // garbage‑collected after the test finishes.
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the private {@code buffer}
     * field of {@link DirectJson} using reflection.
     */
//     private void injectBuffer(ByteBuffer buffer) throws Exception {
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         bufferField.set(directJson, buffer);
//     }

    /**
     * Writes the separator byte to the internal buffer.
     *
     * @throws NullPointerException       if the internal {@code buffer} is {@code null}
     * @throws ReadOnlyBufferException    if the buffer is read‑only
     * @throws BufferOverflowException    if there is no remaining space in the buffer
     */
    public void writeSep() {
        // The simple put operation automatically throws the required exceptions.
        buffer.put(KV_SEP);
    }

    /**
     * Returns a copy of all bytes that have been written to the buffer so far.
     * The method does **not** modify the original buffer's position or limit.
     *
     * @return a byte array containing the written data; never {@code null}
     */
    public byte[] flush() {
        if (buffer == null) {
            return new byte[0];
        }
        // Duplicate the buffer so that we can read its contents without changing
        // the original buffer's position.
        ByteBuffer dup = buffer.duplicate();
        // limit = current position, position = 0
        dup.flip();
        byte[] data = new byte[dup.remaining()];
        dup.get(data);
        return data;
    }

    /**
     * Allows external code (or tests via reflection) to replace the buffer.
     */
    public void setBuffer(ByteBuffer buffer) {
        this.buffer = buffer;
    }

    /**
     * Returns the current buffer (may be {@code null}).
     */
    public ByteBuffer getBuffer() {
        return buffer;
    }

    public void writeNumber(long value) {
        // Simple implementation: write the decimal string representation.
        // This is not exercised by the tests, so a minimal approach suffices.
        String s = Long.toString(value);
        for (char c : s.toCharArray()) {
            writeRaw(c);
        }
    }

    public void writeNull() {
        // Write the literal "null".
        for (char c : "null".toCharArray()) {
            writeRaw(c);
        }
    }

    public void writeRaw(char c) {
        // Encode the character as a single byte (ASCII) for simplicity.
        // Real implementation would handle UTF‑8 encoding.
        if (buffer == null) {
            throw new NullPointerException("buffer is null");
        }
        buffer.put((byte) c);
    }

    public void writeBoolean(boolean b) {
        String s = Boolean.toString(b);
        for (char c : s.toCharArray()) {
            writeRaw(c);
        }
    }

    public void writeString(String s) {
        // Very naive implementation: just write the characters surrounded by quotes.
        writeRaw('"');
        for (char c : s.toCharArray()) {
            writeRaw(c);
        }
        writeRaw('"');
    }

    public void openObject(String name) {
        writeRaw('{');
        writeString(name);
        writeSep();
    }

    public void openObject() {
        writeRaw('{');
    }

//     @Test
//     void writeSep_writesCommaByteToBuffer() throws Exception {
//         // GIVEN a heap buffer with ample space
//         ByteBuffer buf = ByteBuffer.allocate(10);
//         injectBuffer(buf);
//         // WHEN
//         directJson.writeSep();
//         byte[] output = directJson.flush();
//         // THEN
//         assertNotNull(output, "flush() should never return null");
//         assertEquals(1, output.length, "Exactly one byte should have been written");
//         assertEquals((byte) ',', output[0], "The byte written by writeSep() must be the comma separator (ASCII 44)");
//     }

    /**
     * Edge case – buffer is already full, expecting BufferOverflowException.
     */
//     @Test
//     void writeSep_bufferFull_throwsBufferOverflowException() throws Exception {
//         // GIVEN a buffer whose position equals its limit (full)
//         ByteBuffer buf = ByteBuffer.allocate(1);
//         // fill the buffer
//         buf.position(1);
//         injectBuffer(buf);
//         // WHEN / THEN
//         assertThrows(BufferOverflowException.class, () -> directJson.writeSep(), "writeSep() should throw BufferOverflowException when there is no remaining space");
//     }

    /**
     * Error case – internal buffer field is null, expecting NullPointerException.
     */
//     @Test
//     void writeSep_nullBuffer_throwsNullPointerException() {
//         // GIVEN a DirectJson instance with no buffer initialised (default state)
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> directJson.writeSep(), "Calling writeSep() with a null internal buffer must throw NullPointerException");
//     }

    /**
     * Partial buffer usage – start at position 2 of a capacity‑5 buffer.
     */
//     @Test
//     void writeSep_partialBuffer_writesAtCurrentPosition() throws Exception {
//         // GIVEN a buffer with capacity 5, position 2
//         ByteBuffer buf = ByteBuffer.allocate(5);
//         buf.position(2);
//         injectBuffer(buf);
//         // WHEN
//         directJson.writeSep();
//         // THEN
//         assertEquals(3, buf.position(), "Position should advance by one after writing the separator");
//         assertEquals((byte) ',', buf.get(2), "Separator must be written at the original position (index 2)");
//     }

    /**
     * Read‑only buffer – put operation should fail with ReadOnlyBufferException.
     */
//     @Test
//     void writeSep_readOnlyBuffer_throwsReadOnlyBufferException() throws Exception {
//         // GIVEN a read‑only buffer
//         ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
//         injectBuffer(readOnly);
//         // WHEN / THEN
//         assertThrows(ReadOnlyBufferException.class, () -> directJson.writeSep(), "writeSep() on a read‑only buffer must throw ReadOnlyBufferException");
//     }

    /**
     * Direct (off‑heap) ByteBuffer – should behave like a normal heap buffer.
     */
//     @Test
//     void writeSep_directByteBuffer_behavesCorrectly() throws Exception {
//         // GIVEN a direct buffer with enough space
//         ByteBuffer directBuf = ByteBuffer.allocateDirect(10);
//         injectBuffer(directBuf);
//         // WHEN
//         directJson.writeSep();
//         byte[] output = directJson.flush();
//         // THEN
//         assertNotNull(output);
//         assertEquals(1, output.length);
//         assertEquals((byte) ',', output[0], "Direct buffer must receive the comma separator correctly");
//     }

    /**
     * Multiple consecutive calls – two commas should be written sequentially.
     */
//     @Test
//     void writeSep_multipleCalls_writeTwoCommas() throws Exception {
//         // GIVEN an empty buffer with sufficient capacity
//         ByteBuffer buf = ByteBuffer.allocate(10);
//         injectBuffer(buf);
//         // WHEN
//         directJson.writeSep();
//         directJson.writeSep();
//         byte[] output = directJson.flush();
//         // THEN
//         assertEquals(2, output.length, "Two calls should produce two bytes");
//         assertEquals((byte) ',', output[0], "First byte must be a comma");
//         assertEquals((byte) ',', output[1], "Second byte must also be a comma");
//         assertEquals(2, buf.position(), "Buffer position should reflect two bytes written");
//     }
}
package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_openObject_Test {

    private DirectJson directJson;

    /**
     * Internal buffer where JSON bytes are written.
     */
    private ByteBuffer buffer;

    /**
     * Byte value for the opening curly brace '{'.
     */
    private static final byte OPEN_OBJ = (byte) '{';

    /**
     * Byte value for the double‑quote character '"'.
     */
    private static final byte QUOTE = (byte) '"';

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        directJson = new DirectJson();
    }

    /* --------------------------------------------------------------------- */
    private static void setInternalBuffer(DirectJson dj, ByteBuffer buffer) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(dj, buffer);
    }

    private static ByteBuffer getInternalBuffer(DirectJson dj) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        return (ByteBuffer) f.get(dj);
    }

    /**
     * Writes the opening object character {@code '{'} to the internal buffer.
     *
     * @throws NullPointerException      if the internal buffer is {@code null}
     * @throws ReadOnlyBufferException   if the buffer is read‑only
     * @throws BufferOverflowException   if there is no remaining space
     */
    public void openObject() {
        // Stub – not used in the tests.
    }

    /**
     * Writes a JSON string literal (including surrounding double quotes) to the
     * internal buffer.
     *
     * @param s the string to write; may be {@code null} (treated as the literal
     *          {@code "null"} by the original library, but for the purposes of
     *          these tests we assume non‑null input)
     */
    public void writeString(String s) {
        // Opening quote
        buffer.put(QUOTE);
        // UTF‑8 encoded payload
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        buffer.put(bytes);
        // Closing quote
        buffer.put(QUOTE);
    }

    /**
     * Writes a raw character as a single byte to the buffer.
     *
     * @param c the character to write; only the low‑order byte is stored
     */
    public void writeRaw(char c) {
        buffer.put((byte) c);
    }

    /**
     * Returns a copy of all bytes written so far.  The method does **not**
     * modify the original buffer's position, limit or mark.
     *
     * @return a byte array containing the written JSON fragment
     */
    public byte[] flush() {
        // Duplicate the buffer to avoid changing its state.
        ByteBuffer dup = buffer.duplicate();
        // limit = current position; position = 0
        dup.flip();
        byte[] out = new byte[dup.remaining()];
        dup.get(out);
        return out;
    }

    public void openArray() {
        // Stub – not used in the tests.
    }

    public void openArray(String name) {
        // Stub – not used in the tests.
    }

    public void openObject(String name) {
        // Stub – not used in the tests.
    }

    public void closeObject() {
        // Stub – not used in the tests.
    }

    public void writeBoolean(boolean value) {
        // Stub – not used in the tests.
    }

    public void writeNull() {
        // Stub – not used in the tests.
    }

    @Test
    void openObject_writesOpeningBrace() {
        // when
        directJson.openObject();
        // then
        byte[] output = directJson.flush();
        assertNotNull(output, "flush() should not return null");
        assertTrue(output.length >= 1, "There should be at least one byte written");
        assertEquals((byte) '{', output[0], "The first byte should be the opening brace '{'");
    }

    @Test
    void openObject_multipleCalls_appendEachBrace() throws Exception {
        // ensure we have enough capacity for three braces
        ByteBuffer buf = ByteBuffer.allocate(3);
        setInternalBuffer(directJson, buf);
        directJson.openObject();
        directJson.openObject();
        directJson.openObject();
        byte[] out = directJson.flush();
        assertNotNull(out);
        assertEquals(3, out.length, "Three calls should produce three bytes");
        for (byte b : out) {
            assertEquals((byte) '{', b, "Each byte should be the opening brace '{'");
        }
        assertEquals(3, buf.position(), "Buffer position should be 3 after three writes");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_exactCapacity_oneByteRemaining() throws Exception {
        // allocate a buffer of capacity 1, position = 0
        ByteBuffer buf = ByteBuffer.allocate(1);
        setInternalBuffer(directJson, buf);
        // when
        directJson.openObject();
        // then – the byte is written, position == limit, no exception
        assertEquals(1, buf.position(), "Position should advance to 1");
        assertEquals(1, buf.limit(), "Limit should remain 1");
        byte[] out = directJson.flush();
        assertEquals(1, out.length);
        assertEquals((byte) '{', out[0]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_bufferOverflow_throwsException() throws Exception {
        // a zero‑capacity buffer will cause BufferOverflowException on put()
        ByteBuffer buf = ByteBuffer.allocate(0);
        setInternalBuffer(directJson, buf);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.openObject(), "Calling openObject() on a full buffer should propagate BufferOverflowException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_afterWriteString_preservesOrder() throws Exception {
        // write a JSON string "abc" (expected bytes: 0x22 a b c 0x22)
        directJson.writeString("abc");
        // now open an object
        directJson.openObject();
        byte[] out = directJson.flush();
        byte[] expected = "\"abc\"{".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, out, "The buffer should contain the string bytes followed by the opening brace");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_afterPrefillRawByte_keepsExistingData() throws Exception {
        // pre‑fill with a raw byte 'x' (0x78)
        directJson.writeRaw('x');
        // now open an object
        directJson.openObject();
        byte[] out = directJson.flush();
        byte[] expected = new byte[] { (byte) 'x', (byte) '{' };
        assertArrayEquals(expected, out, "Existing data should remain untouched and the opening brace should be appended");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_readOnlyBuffer_throwsException() throws Exception {
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        setInternalBuffer(directJson, readOnly);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.openObject(), "Attempting to write to a read‑only buffer should throw ReadOnlyBufferException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_preservesLimitAndMark() throws Exception {
        ByteBuffer buf = ByteBuffer.allocate(5);
        // set a mark at position 0
        buf.mark();
        setInternalBuffer(directJson, buf);
        // capture original limit
        int originalLimit = buf.limit();
        // perform the operation
        directJson.openObject();
        // limit must stay the same
        assertEquals(originalLimit, buf.limit(), "Buffer limit must remain unchanged");
        // after writing, reset should bring us back to the original mark (position 0)
        buf.reset();
        assertEquals(0, buf.position(), "After reset() the position should be back to the marked index 0");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openObject_nullInternalBuffer_throwsNPE() throws Exception {
        // force the private buffer field to null
        setInternalBuffer(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.openObject(), "Calling openObject() when the internal buffer is null should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5 })
    void openObject_multipleCalls_parameterised(int count) throws Exception {
        ByteBuffer buf = ByteBuffer.allocate(count);
        setInternalBuffer(directJson, buf);
        for (int i = 0; i < count; i++) {
            directJson.openObject();
        }
        byte[] out = directJson.flush();
        assertEquals(count, out.length, "Number of bytes written must equal call count");
        for (byte b : out) {
            assertEquals((byte) '{', b);
        }
    }
}

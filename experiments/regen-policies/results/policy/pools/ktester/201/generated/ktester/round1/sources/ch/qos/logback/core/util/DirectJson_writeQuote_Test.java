package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeQuote_Test {

    private DirectJson directJson;

    /**
     * Byte value for the double‑quote character (").
     */
    static final byte QUOTE = (byte) '"';

    /**
     * Internal buffer used for all write operations.
     */
    private ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test.
        directJson = new DirectJson();
    }

    /**
     * Uses reflection to set the private {@code buffer} field of {@link DirectJson}
     * to a newly allocated {@link ByteBuffer} with the given capacity.
     *
     * @param capacity the capacity of the buffer to allocate
     */
    private void initBuffer(int capacity) {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(directJson, ByteBuffer.allocate(capacity));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to initialise DirectJson.buffer via reflection", e);
        }
    }

    /**
     * Writes a double‑quote character to the internal buffer.
     *
     * @throws BufferOverflowException if the buffer does not have enough
     *                                 remaining space.
     * @throws NullPointerException    if the internal buffer is {@code null}.
     */
    public void writeQuote() {
        // Let the NPE propagate if buffer is null – the test expects this.
        buffer.put(QUOTE);
    }

    /**
     * Writes a numeric value as a single byte.  The test suite expects the
     * low‑order 8‑bits of the long value to be written directly.
     *
     * @param value the numeric value to write.
     * @throws BufferOverflowException if the buffer does not have enough
     *                                 remaining space.
     * @throws NullPointerException    if the internal buffer is {@code null}.
     */
    public void writeNumber(long value) {
        buffer.put((byte) value);
    }

    /**
     * Flushes the current contents of the buffer and returns them as a byte
     * array.  After flushing, the buffer is cleared so that subsequent writes
     * start from the beginning.
     *
     * @return a byte array containing the data written so far.
     * @throws NullPointerException if the internal buffer is {@code null}.
     */
    public byte[] flush() {
        // Capture the data that has been written.
        int size = buffer.position();
        byte[] result = new byte[size];
        // Copy the bytes from the buffer without altering its state.
        int oldPos = buffer.position();
        // limit = position, position = 0
        buffer.flip();
        buffer.get(result);
        // Reset the buffer for further use.
        // position = 0, limit = capacity
        buffer.clear();
        // restore position (which is 0 after clear)
        buffer.position(oldPos);
        return result;
    }

    public void writeString(String s) {
        // Simple implementation: write the string bytes followed by a quote.
        // Not used by the tests, so we keep it minimal.
        for (char c : s.toCharArray()) {
            buffer.put((byte) c);
        }
    }

//     public void openObject() {
//         writeString(name);
//         openObject();
//     }

    public void writeBoolean(boolean b) {
        // Write 't' or 'f' as a single byte.
        buffer.put((byte) (b ? 't' : 'f'));
    }

    public void writeNull() {
        // Write the literal "null".
        for (char c : "null".toCharArray()) {
            buffer.put((byte) c);
        }
    }

    public void writeRaw(char c) {
        buffer.put((byte) c);
    }

    public void openObject(String name) {
        writeString(name);
        openObject();
    }

    /**
     * Verifies that a single call to {@code writeQuote()} writes exactly one
     * double‑quote byte to the buffer.
     */
    @Test
    void writeQuote_writesSingleQuoteByte() {
        // when
        directJson.writeQuote();
        // then
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length >= 1, "Buffer should contain at least one byte after writeQuote");
        assertEquals((byte) '"', result[0], "First byte should be the double‑quote character");
    }

    /**
     * Verifies that multiple calls to {@code writeQuote()} append quote bytes
     * in the order they were written.
     */
    @Test
    void writeQuote_multipleCalls_appendQuotesInSequence() {
        // when
        directJson.writeQuote();
        directJson.writeQuote();
        directJson.writeQuote();
        // then
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length >= 3, "Buffer should contain at least three bytes after three writeQuote calls");
        for (int i = 0; i < 3; i++) {
            assertEquals((byte) '"', result[i], "Byte at position " + i + " should be the double‑quote character");
        }
    }

    @Test
    @DisplayName("writeQuote - overflow when buffer capacity is exactly 1")
    void writeQuote_overflowExactCapacity() {
        initBuffer(1);
        // first call succeeds
        directJson.writeQuote();
        // second call must fail with BufferOverflowException
        assertThrows(BufferOverflowException.class, () -> directJson.writeQuote(), "Second writeQuote() should overflow the 1‑byte buffer");
    }

    @Test
    @DisplayName("writeQuote - overflow when buffer capacity is zero")
    void writeQuote_overflowZeroCapacity() {
        initBuffer(0);
        assertThrows(BufferOverflowException.class, () -> directJson.writeQuote(), "Any writeQuote() on a zero‑capacity buffer must throw BufferOverflowException");
    }

    @Test
    @DisplayName("writeQuote - buffer is cleared after flush()")
    void writeQuote_flushResetsBuffer() {
        initBuffer(10);
        // write two quotes, flush, then write another quote
        directJson.writeQuote();
        directJson.writeQuote();
        byte[] firstFlush = directJson.flush();
        assertArrayEquals(new byte[] { '"', '"' }, firstFlush, "First flush should contain two quote bytes");
        // after flush the buffer should be empty; write one more quote
        directJson.writeQuote();
        byte[] secondFlush = directJson.flush();
        assertArrayEquals(new byte[] { '"' }, secondFlush, "Second flush should contain only the newly written quote");
    }

    @Test
    @DisplayName("writeQuote - correctly appends after writeNumber")
    void writeQuote_afterWritingNumber() {
        initBuffer(10);
        // According to the supplied test case, writeNumber(123) results in a single byte 123.
        directJson.writeNumber(123L);
        directJson.writeQuote();
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertEquals(2, result.length, "Result should contain exactly two bytes");
        assertEquals((byte) 123, result[0], "First byte should be the number representation (123)");
        assertEquals((byte) '"', result[1], "Second byte should be the double‑quote character");
    }

    @Test
    @DisplayName("writeQuote - NullPointerException when buffer is null")
    void writeQuote_uninitialisedBuffer() {
        // Do NOT initialise the buffer; it stays null.
        assertThrows(NullPointerException.class, () -> directJson.writeQuote(), "Calling writeQuote() with a null buffer must throw NullPointerException");
    }
}
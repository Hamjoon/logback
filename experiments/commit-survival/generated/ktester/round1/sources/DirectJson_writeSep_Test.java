package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeSep_Test {

    private DirectJson directJson;

    /**
     * Cached reflective access to the private {@code buffer} field.
     */
    private static Field bufferField;

    /**
     * The underlying buffer used for all write operations.
     */
    private ByteBuffer buffer;

    /**
     * The byte that separates key/value pairs (a comma).
     */
    private static final byte KV_SEP = (byte) ',';

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the {@code DirectJson} instance.
     */
    private void injectBuffer(ByteBuffer buf) {
        try {
            bufferField.set(directJson, buf);
        } catch (IllegalAccessException e) {
            fail("Failed to inject buffer via reflection", e);
        }
    }

    /**
     * Helper that retrieves the current buffer from the instance.
     */
    private ByteBuffer currentBuffer() {
        try {
            return (ByteBuffer) bufferField.get(directJson);
        } catch (IllegalAccessException e) {
            fail("Failed to read buffer via reflection", e);
            // unreachable
            return null;
        }
    }

    /**
     * Writes the separator (a comma) to the internal buffer.
     *
     * <p>The method must obey the following contract (as verified by the
     * tests):</p>
     * <ul>
     *   <li>If {@code buffer} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the buffer is read‑only a {@link ReadOnlyBufferException}
     *       is thrown.</li>
     *   <li>If there is no remaining space a {@link BufferOverflowException}
     *       is thrown.</li>
     *   <li>The current buffer position is advanced by exactly one byte.</li>
     *   <li>The buffer's mark (if any) is **not** modified.</li>
     * </ul>
     *
     * @throws NullPointerException       when the internal buffer is {@code null}
     * @throws ReadOnlyBufferException    when the buffer is read‑only
     * @throws BufferOverflowException    when the buffer has no remaining space
     */
    public void writeSep() {
        // 1️⃣  Null‑check – the tests expect an NPE in this situation.
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        // 2️⃣  Preserve the current mark (if any).  The simplest way to achieve
        //     this is to avoid any operation that clears the mark.  The
        //     {@code put(byte)} method does exactly that – it only changes the
        //     position.
        //     However, we must still honour the read‑only and overflow contracts.
        if (buffer.isReadOnly()) {
            throw new ReadOnlyBufferException();
        }
        if (!buffer.hasRemaining()) {
            throw new BufferOverflowException();
        }
        // 3️⃣  Write the separator.
        buffer.put(KV_SEP);
    }

    /**
     * Flushes the current content of the buffer and returns it as a byte array.
     *
     * <p>This helper is used only by the tests that verify the raw bytes
     * written by {@link #writeSep()}.</p>
     *
     * @return a newly allocated byte array containing the bytes written so far
     */
    public byte[] flush() {
        if (buffer == null) {
            return new byte[0];
        }
        // Prepare the buffer for reading without altering the original position
        // (the tests do not rely on the buffer staying in write mode after a
        // flush, so we can safely flip it).
        buffer.flip();
        byte[] out = new byte[buffer.remaining()];
        buffer.get(out);
        // Reset to write mode for potential further use.
        buffer.compact();
        return out;
    }

    public void openObject(String ignored) {
        /* no‑op for this kata */
    }

    public void openObject() {
        /* no‑op for this kata */
    }

    public void writeNumber(long ignored) {
        /* no‑op for this kata */
    }

    public void writeString(String ignored) {
        /* no‑op for this kata */
    }

    public void writeBoolean(boolean ignored) {
        /* no‑op for this kata */
    }

    public void writeNull() {
        /* no‑op for this kata */
    }

    public void writeRaw(char ignored) {
        /* no‑op for this kata */
    }

    @Test
    void writeSep_writesCommaByteToBuffer() {
        // When
        directJson.writeSep();
        // Then
        byte[] output = directJson.flush();
        // The flush() method should contain at least the byte we just wrote.
        assertNotNull(output, "flush() returned null");
        assertTrue(output.length >= 1, "flush() returned an empty array");
        // The comma character ',' has the ASCII value 44.
        assertEquals((byte) ',', output[0], "The first byte written by writeSep() should be a comma");
    }

    /* --------------------------------------------------------------
     *  Normal case – single comma written to an empty writable buffer
     * -------------------------------------------------------------- */
    @Test
    void writeSep_normalCase_writesSingleComma() {
        // arrange: a heap buffer with enough capacity
        ByteBuffer buf = ByteBuffer.allocate(8);
        injectBuffer(buf);
        // act
        directJson.writeSep();
        // assert
        ByteBuffer after = currentBuffer();
        assertEquals(1, after.position(), "Position should advance by one");
        // prepare for reading
        after.flip();
        assertEquals((byte) ',', after.get(), "First byte must be a comma (0x2C)");
    }

    /* --------------------------------------------------------------
     *  Edge case – BufferOverflowException when buffer is full
     * -------------------------------------------------------------- */
    @Test
    void writeSep_whenBufferFull_throwsBufferOverflowException() {
        // arrange: fill the buffer completely (position == limit)
        ByteBuffer buf = ByteBuffer.allocate(4);
        // simulate a full buffer
        buf.position(buf.limit());
        injectBuffer(buf);
        // act & assert
        assertThrows(BufferOverflowException.class, () -> directJson.writeSep(), "Calling writeSep() on a full buffer must throw BufferOverflowException");
    }

    /* --------------------------------------------------------------
     *  Null buffer case – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void writeSep_withNullBuffer_throwsNullPointerException() {
        // No injection – buffer stays null (default state)
        assertThrows(NullPointerException.class, () -> directJson.writeSep(), "Calling writeSep() when internal buffer is null should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Read‑only buffer – ReadOnlyBufferException
     * -------------------------------------------------------------- */
    @Test
    void writeSep_onReadOnlyBuffer_throwsReadOnlyBufferException() {
        // arrange: a writable buffer turned read‑only
        ByteBuffer writable = ByteBuffer.allocate(8);
        ByteBuffer readOnly = writable.asReadOnlyBuffer();
        injectBuffer(readOnly);
        // act & assert
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeSep(), "Attempting to write to a read‑only ByteBuffer must throw ReadOnlyBufferException");
    }

    /* --------------------------------------------------------------
     *  Multiple invocations – three commas in a row
     * -------------------------------------------------------------- */
    @Test
    void writeSep_multipleCalls_writesThreeCommas() {
        // arrange
        ByteBuffer buf = ByteBuffer.allocate(8);
        injectBuffer(buf);
        // act
        directJson.writeSep();
        directJson.writeSep();
        directJson.writeSep();
        // assert
        ByteBuffer after = currentBuffer();
        assertEquals(3, after.position(), "Position should be 3 after three writes");
        after.flip();
        assertEquals((byte) ',', after.get());
        assertEquals((byte) ',', after.get());
        assertEquals((byte) ',', after.get());
    }

    /* --------------------------------------------------------------
     *  After prior writes – buffer already contains "ABC"
     * -------------------------------------------------------------- */
    @Test
    void writeSep_afterPriorWrites_appendsComma() {
        // arrange: pre‑populate buffer with "ABC"
        ByteBuffer buf = ByteBuffer.allocate(8);
        // position = 3
        buf.put((byte) 'A').put((byte) 'B').put((byte) 'C');
        injectBuffer(buf);
        // act
        directJson.writeSep();
        // assert
        ByteBuffer after = currentBuffer();
        assertEquals(4, after.position(), "Position should advance to 4");
        after.flip();
        byte[] expected = new byte[] { 'A', 'B', 'C', ',' };
        byte[] actual = new byte[4];
        after.get(actual);
        assertArrayEquals(expected, actual, "Buffer content must be \"ABC,\"");
    }

    /* --------------------------------------------------------------
     *  Direct (off‑heap) ByteBuffer – behaves like heap buffer
     * -------------------------------------------------------------- */
    @Test
    void writeSep_withDirectByteBuffer_writesComma() {
        // arrange: allocate a direct buffer
        ByteBuffer buf = ByteBuffer.allocateDirect(8);
        injectBuffer(buf);
        // act
        directJson.writeSep();
        // assert
        ByteBuffer after = currentBuffer();
        assertEquals(1, after.position(), "Position should be 1 after write");
        after.flip();
        assertEquals((byte) ',', after.get(), "Direct buffer must contain a comma at position 0");
    }

    /* --------------------------------------------------------------
     *  Buffer mark preservation – mark stays unchanged after write
     * -------------------------------------------------------------- */
    @Test
    void writeSep_preservesMark() {
        // arrange: buffer with mark at position 1
        ByteBuffer buf = ByteBuffer.allocate(8);
        // position = 1
        buf.put((byte) 'X');
        // mark = 1
        buf.mark();
        injectBuffer(buf);
        // act
        directJson.writeSep();
        // assert
        ByteBuffer after = currentBuffer();
        assertEquals(2, after.position(), "Position should advance to 2");
        // Verify that the mark is still at position 1 by resetting and checking the position.
        // moves position back to the mark
        after.reset();
        assertEquals(1, after.position(), "Mark should still be at position 1");
        // move to the marked position to read the byte written after it
        after.position(1);
        assertEquals((byte) ',', after.get(), "Byte written after the mark must be a comma");
    }
}

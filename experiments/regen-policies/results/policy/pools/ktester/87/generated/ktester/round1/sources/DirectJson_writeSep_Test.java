package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeSep_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test.
        directJson = new DirectJson();
    }

    /**
     * Utility to inject a ByteBuffer into the private {@code buffer} field.
     */
    private void injectBuffer(ByteBuffer buf) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, buf);
    }

    @Test
    void writeSep_writesCommaByte() {
        // given – a DirectJson with an empty buffer (handled by the constructor)
        // when – we write the separator
        directJson.writeSep();
        // then – the flushed byte array should contain exactly one comma character
        byte[] result = directJson.flush();
        // The separator is defined as ',' (ASCII 44)
        assertNotNull(result, "flush() should not return null");
        assertEquals(1, result.length, "Buffer should contain exactly one byte after writeSep()");
        assertEquals((byte) ',', result[0], "The byte written should be the comma separator");
    }

    /* -------------------------------------------------------------
     *  Normal operation – single separator
     * ------------------------------------------------------------- */
    @Test
    void writeSep_singleSeparator_writesCommaByte() throws Exception {
        // given – a writable buffer with ample space
        ByteBuffer buf = ByteBuffer.allocate(10);
        injectBuffer(buf);
        // when
        directJson.writeSep();
        // then – flush should contain exactly one ',' byte
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() must not return null");
        assertEquals(1, result.length, "Exactly one byte should be written");
        assertEquals((byte) ',', result[0], "The written byte must be the comma separator");
    }

    /* -------------------------------------------------------------
     *  Normal operation – multiple separators
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3, 5 })
    void writeSep_multipleSeparators_writesCorrectCount(int count) throws Exception {
        // given – a buffer large enough for the requested count
        ByteBuffer buf = ByteBuffer.allocate(count + 5);
        injectBuffer(buf);
        // when – call writeSep() 'count' times
        for (int i = 0; i < count; i++) {
            directJson.writeSep();
        }
        // then – the flushed array must contain exactly 'count' commas
        byte[] result = directJson.flush();
        assertNotNull(result);
        assertEquals(count, result.length, "Number of written bytes should match calls");
        for (byte b : result) {
            assertEquals((byte) ',', b, "Each byte must be the comma separator");
        }
    }

    /* -------------------------------------------------------------
     *  Buffer overflow handling
     * ------------------------------------------------------------- */
    @Test
    void writeSep_bufferOverflow_throwsBufferOverflowException() throws Exception {
        // given – a buffer with zero remaining capacity (position == limit)
        ByteBuffer buf = ByteBuffer.allocate(1);
        // now remaining() == 0
        buf.position(1);
        injectBuffer(buf);
        // when / then – BufferOverflowException must propagate
        assertThrows(BufferOverflowException.class, () -> directJson.writeSep(), "Writing to a full buffer should throw BufferOverflowException");
    }

    /* -------------------------------------------------------------
     *  Null buffer safety
     * ------------------------------------------------------------- */
    @Test
    void writeSep_nullBuffer_throwsNullPointerException() throws Exception {
        // given – explicitly set the internal buffer to null
        injectBuffer(null);
        // when / then – NPE is expected
        assertThrows(NullPointerException.class, () -> directJson.writeSep(), "Calling writeSep() with a null buffer should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Exact capacity write
     * ------------------------------------------------------------- */
    @Test
    void writeSep_exactCapacity_writesAndAdvancesPosition() throws Exception {
        // given – a buffer whose remaining capacity is exactly one byte
        ByteBuffer buf = ByteBuffer.allocate(1);
        injectBuffer(buf);
        // when
        directJson.writeSep();
        // then – the byte is written and position equals limit
        assertEquals(1, buf.position(), "Position should be advanced to 1");
        assertEquals(buf.limit(), buf.position(), "Position should equal limit after exact write");
        byte[] result = directJson.flush();
        assertEquals(1, result.length);
        assertEquals((byte) ',', result[0]);
    }

    /* -------------------------------------------------------------
     *  Write after previous data
     * ------------------------------------------------------------- */
    @Test
    void writeSep_afterExistingData_appendsCorrectly() throws Exception {
        // given – buffer pre‑populated with "ABC"
        ByteBuffer buf = ByteBuffer.allocate(10);
        // position = 3
        buf.put((byte) 'A').put((byte) 'B').put((byte) 'C');
        injectBuffer(buf);
        // when
        directJson.writeSep();
        // then – buffer should contain "ABC," and position = 4
        assertEquals(4, buf.position(), "Position should be 4 after appending separator");
        byte[] result = directJson.flush();
        assertEquals(4, result.length);
        assertArrayEquals(new byte[] { 'A', 'B', 'C', ',' }, result);
    }

    /* -------------------------------------------------------------
     *  Read‑only buffer handling
     * ------------------------------------------------------------- */
    @Test
    void writeSep_readOnlyBuffer_throwsReadOnlyBufferException() throws Exception {
        // given – a read‑only view of a writable buffer
        ByteBuffer writable = ByteBuffer.allocate(5);
        ByteBuffer readOnly = writable.asReadOnlyBuffer();
        injectBuffer(readOnly);
        // when / then – attempting to write must throw ReadOnlyBufferException
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeSep(), "Writing to a read‑only buffer should throw ReadOnlyBufferException");
    }

    /* -------------------------------------------------------------
     *  Sliced buffer behavior
     * ------------------------------------------------------------- */
    @Test
    void writeSep_slicedBuffer_writesAtSliceOffset() throws Exception {
        // given – a larger backing buffer, slice starts at index 5
        ByteBuffer backing = ByteBuffer.allocate(20);
        backing.position(5);
        // slice position 0 maps to backing index 5
        ByteBuffer slice = backing.slice();
        injectBuffer(slice);
        // when
        directJson.writeSep();
        // then – slice's position should be 1 and backing buffer at index 5 must be ','
        assertEquals(1, slice.position(), "Slice position should advance to 1");
        assertEquals((byte) ',', backing.get(5), "Backing buffer at slice offset must contain ','");
    }

    /* -------------------------------------------------------------
     *  Buffer after flip (no remaining space)
     * ------------------------------------------------------------- */
    @Test
    void writeSep_noRemainingAfterFlip_throwsBufferOverflowException() throws Exception {
        // given – fill the buffer, flip, then set limit to current position (0 remaining)
        ByteBuffer buf = ByteBuffer.allocate(4);
        // position = 1
        buf.put((byte) 'x');
        // position = 0, limit = 1
        buf.flip();
        // now remaining() == 0
        buf.limit(0);
        injectBuffer(buf);
        // when / then – BufferOverflowException should be thrown
        assertThrows(BufferOverflowException.class, () -> directJson.writeSep(), "Writing when no remaining space should throw BufferOverflowException");
    }
}

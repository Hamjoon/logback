package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;

class DirectJson_openArray_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        directJson = new DirectJson();
    }

    /**
     * Helper to inject a ByteBuffer into the private {@code buffer} field.
     */
    private void injectBuffer(ByteBuffer buf) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(directJson, buf);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void openArray_writesOpeningBracket() {
        // Allocate a fresh buffer with ample capacity.
        injectBuffer(ByteBuffer.allocate(10));
        // when
        directJson.openArray();
        // then
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertEquals(1, result.length, "Exactly one byte should have been written");
        assertEquals('[', (char) result[0], "First byte should be the '[' character");
    }

    @Test
    void openArray_multipleCalls_appendBrackets() {
        // when
        directJson.openArray();
        directJson.openArray();
        directJson.openArray();
        // then
        byte[] result = directJson.flush();
        assertNotNull(result);
        assertEquals(3, result.length, "Three calls to openArray() should produce three bytes");
        for (byte b : result) {
            assertEquals('[', (char) b, "Each byte should be the '[' character");
        }
    }

    @Test
    @DisplayName("openArray() appends '[' after existing data")
    void openArray_appendsAfterExistingData() {
        // Prepare a buffer containing "abc".
        ByteBuffer buf = ByteBuffer.allocate(10);
        // position = 3
        buf.put((byte) 'a').put((byte) 'b').put((byte) 'c');
        injectBuffer(buf);
        // when
        directJson.openArray();
        // then
        byte[] result = directJson.flush();
        assertArrayEquals(new byte[] { 'a', 'b', 'c', '[' }, result, "Buffer should contain original bytes followed by '['");
    }

    @Test
    @DisplayName("openArray() succeeds when buffer capacity equals 1")
    void openArray_exactCapacity() {
        // Buffer capacity exactly 1 byte.
        injectBuffer(ByteBuffer.allocate(1));
        // when
        directJson.openArray();
        // then
        byte[] result = directJson.flush();
        assertArrayEquals(new byte[] { '[' }, result, "Single-byte buffer should contain only the '[' character");
    }

    @Test
    @DisplayName("openArray() throws BufferOverflowException when buffer is full")
    void openArray_bufferOverflowWhenFull() {
        // Buffer with capacity 1 already filled.
        ByteBuffer buf = ByteBuffer.allocate(1);
        // position == limit
        buf.put((byte) 'x');
        injectBuffer(buf);
        // then
        assertThrows(BufferOverflowException.class, () -> directJson.openArray(), "Writing to a full buffer should raise BufferOverflowException");
    }

    @Test
    @DisplayName("openArray() propagates ReadOnlyBufferException for read‑only buffer")
    void openArray_readOnlyBuffer() {
        // Create a read‑only buffer.
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        injectBuffer(readOnly);
        // then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.openArray(), "Attempting to write to a read‑only buffer must throw ReadOnlyBufferException");
    }

    @Test
    @DisplayName("openArray() works with a sliced buffer that has exactly one byte remaining")
    void openArray_sliceExactRemaining() {
        // Parent buffer with some data; slice starts at position 4, limit 5.
        ByteBuffer parent = ByteBuffer.allocate(5);
        // pos=4
        parent.put((byte) 'a').put((byte) 'b').put((byte) 'c').put((byte) 'd');
        // limit=4, position=0 for reading (not needed)
        parent.flip();
        // set position to 4
        parent.position(4);
        // capacity = 1, position 0, limit 1
        ByteBuffer slice = parent.slice();
        injectBuffer(slice);
        // when
        directJson.openArray();
        // then
        // The slice should now contain '[' at its position 0.
        assertEquals(1, slice.position(), "Slice position should advance to 1 after write");
        // prepare for reading
        slice.flip();
        assertEquals('[', (char) slice.get(), "Slice should contain '['");
        // Parent buffer's position must remain unchanged.
        assertEquals(4, parent.position(), "Parent buffer's position should stay unchanged when writing through a slice");
    }

    @Test
    @DisplayName("openArray() throws BufferOverflowException for sliced buffer with no remaining space")
    void openArray_sliceNoRemaining() {
        // Parent buffer fully filled; slice will have remaining = 0.
        ByteBuffer parent = ByteBuffer.allocate(3);
        // position = limit = 3
        parent.put((byte) 'x').put((byte) 'y').put((byte) 'z');
        parent.position(3);
        // remaining = 0
        ByteBuffer slice = parent.slice();
        injectBuffer(slice);
        // then
        assertThrows(BufferOverflowException.class, () -> directJson.openArray(), "Writing to a slice with no remaining space must throw BufferOverflowException");
    }

    @Test
    @DisplayName("openArray() throws NullPointerException when internal buffer is null")
    void openArray_nullBuffer() throws Exception {
        // Explicitly set the private buffer field to null.
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, null);
        // then
        assertThrows(NullPointerException.class, () -> directJson.openArray(), "Calling openArray() with a null buffer should raise NullPointerException");
    }

    @Test
    @DisplayName("openArray() throws BufferOverflowException when position equals limit")
    void openArray_positionAtLimit() {
        // Buffer where position == limit (no remaining space).
        ByteBuffer buf = ByteBuffer.allocate(4);
        // position = 2
        buf.put((byte) 'a').put((byte) 'b');
        // set limit equal to current position
        buf.limit(2);
        injectBuffer(buf);
        // then
        assertThrows(BufferOverflowException.class, () -> directJson.openArray(), "Writing when position == limit must throw BufferOverflowException");
    }
}

package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;
import java.nio.ReadOnlyBufferException;

class DirectJson_writeRaw_2_Test {

    private DirectJson directJson;

    // enough for most tests
    private static final int DEFAULT_CAPACITY = 64;

    @BeforeEach
    void setupBeforeEach()throws Exception {
        directJson = new DirectJson();
        // Initialise a writable heap buffer for the default tests.
        setBuffer(directJson, ByteBuffer.allocate(DEFAULT_CAPACITY));
    }

    @AfterEach
    void teardownAfterEach() {
        // The DirectJson instance does not hold external resources that need explicit cleanup.
        directJson = null;
    }

    /**
     * Sets the private {@code buffer} field of a DirectJson instance.
     */
    private static void setBuffer(DirectJson target, ByteBuffer buffer) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(target, buffer);
    }

    /**
     * Retrieves the current buffer (for assertions).
     */
    private static ByteBuffer getBuffer(DirectJson target) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        return (ByteBuffer) f.get(target);
    }

    @Test
    @DisplayName("writeRaw(byte[]) writes the exact byte sequence to the buffer")
    void testWriteRawWritesBytes() {
        // GIVEN
        byte[] input = new byte[] { 10, 20, 30, 40, 50 };
        // WHEN
        directJson.writeRaw(input);
        byte[] result = directJson.flush();
        // THEN
        // The flush result should start with the bytes we wrote.
        // Since the buffer may be larger than the written data, we compare only the prefix.
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length >= input.length, "Resulting array should be at least as long as the input");
        for (int i = 0; i < input.length; i++) {
            assertEquals(input[i], result[i], "Byte at position " + i + " should match the input");
        }
    }

    @Test
    @DisplayName("writeRaw with empty array does not alter buffer")
    void testWriteRawEmptyArray()throws Exception {
        // GIVEN
        byte[] empty = new byte[0];
        setBuffer(directJson, ByteBuffer.allocate(32));
        byte[] before = directJson.flush();
        // WHEN
        directJson.writeRaw(empty);
        byte[] after = directJson.flush();
        // THEN
        assertArrayEquals(before, after, "Writing an empty array should leave the buffer unchanged");
    }

    @Test
    @DisplayName("writeRaw throws NullPointerException when null is passed")
    void testWriteRawNullArray()throws Exception {
        // GIVEN
        byte[] nullArray = null;
        setBuffer(directJson, ByteBuffer.allocate(32));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> directJson.writeRaw(nullArray), "Calling writeRaw with null should throw NullPointerException");
    }

    @Test
    @DisplayName("Normal non‑empty write when buffer has sufficient capacity")
    void testWriteRawNormalWrite() throws Exception {
        // "Hello"
        byte[] data = new byte[] { 72, 101, 108, 108, 111 };
        setBuffer(directJson, ByteBuffer.allocate(10));
        directJson.writeRaw(data);
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(data.length, buf.position(), "Buffer position should advance by the number of written bytes");
        for (int i = 0; i < data.length; i++) {
            assertEquals(data[i], buf.get(i), "Byte at buffer index " + i + " must match the input");
        }
    }

    @Test
    @DisplayName("Empty array is a no‑op and does not change position")
    void testWriteRawEmptyArrayNoEffect() throws Exception {
        setBuffer(directJson, ByteBuffer.allocate(10));
        ByteBuffer buf = getBuffer(directJson);
        int initialPos = buf.position();
        directJson.writeRaw(new byte[0]);
        assertEquals(initialPos, buf.position(), "Buffer position must remain unchanged after writing an empty array");
    }

    @Test
    @DisplayName("Writing a byte array larger than remaining capacity throws BufferOverflowException")
    void testWriteRawOverflow() throws Exception {
        byte[] tooBig = new byte[] { 1, 2, 3, 4, 5, 6 };
        // Buffer with only 5 bytes remaining.
        setBuffer(directJson, ByteBuffer.allocate(5));
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw(tooBig), "Expected BufferOverflowException when writing beyond remaining capacity");
    }

    @Test
    @DisplayName("Exact‑capacity write succeeds")
    void testWriteRawExactCapacity() throws Exception {
        byte[] data = new byte[] { 10, 20, 30, 40 };
        setBuffer(directJson, ByteBuffer.allocate(data.length));
        directJson.writeRaw(data);
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(data.length, buf.position(), "Position should be advanced to the buffer's limit");
        for (int i = 0; i < data.length; i++) {
            assertEquals(data[i], buf.get(i), "Byte at index " + i + " must match the input");
        }
    }

    @Test
    @DisplayName("Sequential writes append without overwriting")
    void testWriteRawSequentialWrites() throws Exception {
        setBuffer(directJson, ByteBuffer.allocate(10));
        // First write
        byte[] first = new byte[] { 1, 2, 3 };
        directJson.writeRaw(first);
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(first.length, buf.position(), "After first write, position should be 3");
        for (int i = 0; i < first.length; i++) {
            assertEquals(first[i], buf.get(i));
        }
        // Second write
        byte[] second = new byte[] { 4, 5 };
        directJson.writeRaw(second);
        assertEquals(first.length + second.length, buf.position(), "After second write, position should be 5");
        for (int i = 0; i < second.length; i++) {
            assertEquals(second[i], buf.get(first.length + i));
        }
    }

    @Test
    @DisplayName("Signed byte values are written using two's‑complement representation")
    void testWriteRawSignedBytes() throws Exception {
        byte[] signed = new byte[] { -1, -128, 0, 127 };
        setBuffer(directJson, ByteBuffer.allocate(8));
        directJson.writeRaw(signed);
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(signed.length, buf.position(), "Position must reflect number of written bytes");
        // Expected raw values in unsigned form for clarity
        int[] expected = { 0xFF, 0x80, 0x00, 0x7F };
        for (int i = 0; i < signed.length; i++) {
            assertEquals((byte) expected[i], buf.get(i), "Byte at index " + i + " should match two's‑complement representation");
        }
    }

    @Test
    @DisplayName("Write to a read‑only buffer throws ReadOnlyBufferException")
    void testWriteRawReadOnlyBuffer() throws Exception {
        byte[] data = new byte[] { 9, 9, 9 };
        ByteBuffer ro = ByteBuffer.allocate(10).asReadOnlyBuffer();
        setBuffer(directJson, ro);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw(data), "Expected ReadOnlyBufferException for write on a read‑only buffer");
    }

    @Test
    @DisplayName("Empty array on a read‑only buffer still triggers ReadOnlyBufferException")
    void testWriteRawReadOnlyEmptyArray() throws Exception {
        ByteBuffer ro = ByteBuffer.allocate(10).asReadOnlyBuffer();
        setBuffer(directJson, ro);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw(new byte[0]), "Even an empty write must raise ReadOnlyBufferException on a read‑only buffer");
    }

    @Test
    @DisplayName("Read‑only buffer with insufficient capacity still throws ReadOnlyBufferException")
    void testWriteRawReadOnlyOverflow() throws Exception {
        byte[] data = new byte[] { 10, 20, 30, 40, 50, 60 };
        ByteBuffer ro = ByteBuffer.allocate(5).asReadOnlyBuffer();
        setBuffer(directJson, ro);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw(data), "ReadOnlyBufferException should be thrown before capacity checks");
    }

    @Test
    @DisplayName("Internal null buffer leads to NullPointerException")
    void testWriteRawInternalNullBuffer() throws Exception {
        // Explicitly set the private buffer to null.
        setBuffer(directJson, null);
        byte[] data = new byte[] { 0 };
        assertThrows(NullPointerException.class, () -> directJson.writeRaw(data), "Calling writeRaw when internal buffer is null must throw NPE");
    }
}
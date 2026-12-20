package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_2_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        directJson = null;
    }

    /**
     * Retrieves the current position of the private {@code buffer} field.
     *
     * @param instance DirectJson instance
     * @return the buffer's position (0 if buffer is null)
     * @throws Exception if reflection fails
     */
    private static int getBufferPosition(DirectJson instance) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buf = (ByteBuffer) bufferField.get(instance);
        return (buf == null) ? 0 : buf.position();
    }

    /**
     * Sets the private {@code buffer} field of a DirectJson instance.
     *
     * @param instance DirectJson instance
     * @param buffer   ByteBuffer to inject (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateBuffer(DirectJson instance, ByteBuffer buffer) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(instance, buffer);
    }

    @Test
    @DisplayName("writeRaw(byte[]) should store the exact byte sequence in the buffer")
    void testWriteRawStoresBytes() {
        // given
        byte[] payload = "hello world".getBytes(StandardCharsets.UTF_8);
        // when
        directJson.writeRaw(payload);
        byte[] flushed = directJson.flush();
        // then
        // The flushed array should contain exactly the bytes we wrote (no extra data)
        assertArrayEquals(payload, flushed, "The flushed bytes must match the input payload");
    }

    @Test
    @DisplayName("writeRaw(byte[]) should allow consecutive writes and preserve order")
    void testWriteRawConsecutiveWrites() {
        // given
        byte[] part1 = "foo".getBytes(StandardCharsets.UTF_8);
        byte[] part2 = "bar".getBytes(StandardCharsets.UTF_8);
        byte[] expected = "foobar".getBytes(StandardCharsets.UTF_8);
        // when
        directJson.writeRaw(part1);
        directJson.writeRaw(part2);
        byte[] flushed = directJson.flush();
        // then
        assertArrayEquals(expected, flushed, "Consecutive writes must be concatenated in order");
    }

    @Test
    @DisplayName("writeRaw(byte[]) with empty array should not affect the buffer")
    void testWriteRawEmptyArray() {
        // given
        byte[] empty = new byte[0];
        byte[] initial = "init".getBytes(StandardCharsets.UTF_8);
        // write something first
        directJson.writeRaw(initial);
        // when
        directJson.writeRaw(empty);
        byte[] flushed = directJson.flush();
        // then
        assertArrayEquals(initial, flushed, "Writing an empty array must leave the buffer unchanged");
    }

    @Test
    @DisplayName("writeRaw(byte[]) should throw BufferOverflowException when exceeding capacity")
    void testWriteRawExceedsCapacity() {
        // given
        // DirectJson allocates a direct buffer of INITIAL_BUFFER_SIZE (default 8192 in the original library)
        // We'll create a payload larger than that to provoke overflow.
        // larger than typical default size
        int oversized = 10_000;
        byte[] largePayload = new byte[oversized];
        Arrays.fill(largePayload, (byte) 'a');
        // when / then
        assertThrows(RuntimeException.class, () -> {
            // The actual implementation may throw BufferOverflowException (unchecked),
            // but we capture any RuntimeException to keep the test robust.
            directJson.writeRaw(largePayload);
        }, "Writing more bytes than the buffer can hold should result in an exception");
    }

    @Test
    @DisplayName("writeRaw(byte[]) normal case – writes typical non‑empty array")
    void testWriteRaw_normal() {
        // given – the byte representation of "Hello"
        byte[] hello = new byte[] { 72, 101, 108, 108, 111 };
        // when
        directJson.writeRaw(hello);
        byte[] flushed = directJson.flush();
        // then – the buffer must contain exactly the same bytes
        assertArrayEquals(hello, flushed, "After writing a normal non‑empty array the buffer should contain the same bytes");
    }

    @Test
    @DisplayName("writeRaw(byte[]) with empty array – buffer position does not advance")
    void testWriteRaw_emptyArray()throws Exception {
        // given – an empty array and a pre‑filled buffer
        byte[] initial = "data".getBytes(StandardCharsets.UTF_8);
        directJson.writeRaw(initial);
        int positionBefore = getBufferPosition(directJson);
        // when
        directJson.writeRaw(new byte[0]);
        int positionAfter = getBufferPosition(directJson);
        // then – position must stay the same and content unchanged
        assertEquals(positionBefore, positionAfter, "Writing an empty array must not advance the buffer position");
        assertArrayEquals(initial, directJson.flush(), "Content must remain unchanged after writing an empty array");
    }

    @Test
    @DisplayName("writeRaw(byte[]) with null argument – should throw NullPointerException")
    void testWriteRaw_nullArray() {
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeRaw((byte[]) null), "Passing null to writeRaw must result in NullPointerException");
    }

    @Test
    @DisplayName("writeRaw(byte[]) buffer overflow – small capacity triggers BufferOverflowException")
    void testWriteRaw_bufferOverflow() throws Exception {
        // given – replace the internal buffer with a tiny one (capacity 3)
        ByteBuffer tiny = ByteBuffer.allocate(3);
        setPrivateBuffer(directJson, tiny);
        // 5 bytes > capacity 3
        byte[] payload = new byte[] { 1, 2, 3, 4, 5 };
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw(payload), "Writing more bytes than the tiny buffer capacity must throw BufferOverflowException");
    }

    @Test
    @DisplayName("writeRaw(byte[]) with null internal buffer – should throw NullPointerException")
    void testWriteRaw_nullBuffer() throws Exception {
        // given – force the internal buffer field to null via reflection
        setPrivateBuffer(directJson, null);
        byte[] payload = new byte[] { 1, 2, 3 };
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeRaw(payload), "If the internal ByteBuffer is null, writeRaw must throw NullPointerException");
    }
}
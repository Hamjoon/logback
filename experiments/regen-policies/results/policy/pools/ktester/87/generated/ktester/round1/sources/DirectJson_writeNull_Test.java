package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNull_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test
        directJson = new DirectJson();
    }

    /**
     * Sets the private {@code buffer} field of a {@link DirectJson} instance.
     */
    private static void setBuffer(DirectJson dj, ByteBuffer buf) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(dj, buf);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the current position of the internal ByteBuffer.
     */
    private static int getPosition(DirectJson dj) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) f.get(dj);
            return buf.position();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the bytes currently written in the internal buffer (up to its position).
     */
    private static byte[] getWrittenBytes(DirectJson dj) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) f.get(dj);
            // Duplicate to avoid altering the original buffer's state
            ByteBuffer dup = buf.duplicate();
            // limit = position, position = 0
            dup.flip();
            byte[] bytes = new byte[dup.remaining()];
            dup.get(bytes);
            return bytes;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void writeNull_writesExpectedBytes() {
        // given
        // (directJson already instantiated in @BeforeEach)
        // when
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        byte[] expected = "null,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual, "writeNull should output the bytes for \"null,\"");
    }

    @Test
    void writeNull_multipleCalls_appendCorrectly() {
        // given
        // (directJson already instantiated)
        // when
        // first null
        directJson.writeNull();
        // second null
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        byte[] expected = "null,null,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual, "Multiple writeNull calls should concatenate \"null,\" sequences");
    }

    @Test
    void writeNull_singleCall_exactCapacityFive() {
        // Buffer capacity exactly 5 (size needed for "null,")
        ByteBuffer buf = ByteBuffer.allocate(5);
        setBuffer(directJson, buf);
        directJson.writeNull();
        byte[] actual = getWrittenBytes(directJson);
        byte[] expected = "null,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual, "writeNull should succeed when buffer capacity equals 5");
        assertEquals(5, getPosition(directJson), "Buffer position must be 5 after writing \"null,\"");
    }

    @Test
    void writeNull_twoCalls_fillExactCapacityTen() {
        // Buffer capacity 10, enough for two "null," sequences
        ByteBuffer buf = ByteBuffer.allocate(10);
        setBuffer(directJson, buf);
        directJson.writeNull();
        directJson.writeNull();
        byte[] actual = getWrittenBytes(directJson);
        byte[] expected = "null,null,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual, "Two writeNull calls should fill a 10‑byte buffer");
        assertEquals(10, getPosition(directJson), "Buffer position must be 10 after two writes");
    }

    @Test
    void writeNull_singleCall_capacityTen() {
        // Buffer capacity 10, single call – should leave 5 free bytes
        ByteBuffer buf = ByteBuffer.allocate(10);
        setBuffer(directJson, buf);
        directJson.writeNull();
        byte[] actual = getWrittenBytes(directJson);
        byte[] expected = "null,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual);
        assertEquals(5, getPosition(directJson), "Position should be 5 after one write");
        assertEquals(5, buf.remaining(), "Five bytes should remain free");
    }

    @Test
    void writeNull_bufferOverflow_capacityFour() {
        // Capacity 4 – not enough for "null,"
        ByteBuffer buf = ByteBuffer.allocate(4);
        setBuffer(directJson, buf);
        assertThrows(BufferOverflowException.class, () -> directJson.writeNull(), "writeNull must throw BufferOverflowException when buffer is too small");
    }

    @Test
    void writeNull_bufferOverflow_secondCall_capacitySeven() {
        // Capacity 7 – first call succeeds (5 bytes), second call should overflow
        ByteBuffer buf = ByteBuffer.allocate(7);
        setBuffer(directJson, buf);
        // first call succeeds
        directJson.writeNull();
        // second call must fail
        assertThrows(BufferOverflowException.class, () -> directJson.writeNull(), "Second writeNull should overflow when only 2 bytes remain");
    }

    @Test
    void writeNull_readOnlyBuffer_throwsException() {
        // Create a read‑only buffer
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        setBuffer(directJson, readOnly);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeNull(), "writeNull must throw ReadOnlyBufferException for a read‑only buffer");
    }

    @Test
    void writeNull_afterWriteRaw_appendsCorrectly() {
        // Buffer capacity 20, writeRaw("xyz") first
        ByteBuffer buf = ByteBuffer.allocate(20);
        setBuffer(directJson, buf);
        // writes 'x','y','z'
        directJson.writeRaw("xyz");
        directJson.writeNull();
        byte[] actual = getWrittenBytes(directJson);
        byte[] expected = "xyznull,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual, "writeNull should correctly follow previous raw bytes");
        assertEquals(8, getPosition(directJson), "Position should be 8 after \"xyznull,\"");
    }

    @Test
    void writeNull_successAfterPartialWrite_capacityTen() {
        // Capacity 10, writeRaw("12") first (2 bytes)
        ByteBuffer buf = ByteBuffer.allocate(10);
        setBuffer(directJson, buf);
        directJson.writeRaw("12");
        // should succeed, total 7 bytes used
        directJson.writeNull();
        byte[] actual = getWrittenBytes(directJson);
        byte[] expected = "12null,".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual);
        assertEquals(7, getPosition(directJson), "Position should be 7 after writing \"12null,\"");
        assertEquals(3, buf.remaining(), "Three bytes should remain free");
    }

    @Test
    void writeNull_secondCall_overflowsAfterPartialWrite() {
        // Continue from previous state: capacity 10, 2 bytes already written
        ByteBuffer buf = ByteBuffer.allocate(10);
        setBuffer(directJson, buf);
        // 2 bytes
        directJson.writeRaw("12");
        // 5 more bytes, position = 7
        directJson.writeNull();
        // Second writeNull should overflow (only 3 bytes left)
        assertThrows(BufferOverflowException.class, () -> directJson.writeNull(), "Second writeNull must overflow when only 3 bytes remain");
    }

    @Test
    void writeNull_positionVerification_capacityEight() {
        // Capacity 8, after one write position must be 5
        ByteBuffer buf = ByteBuffer.allocate(8);
        setBuffer(directJson, buf);
        directJson.writeNull();
        assertEquals(5, getPosition(directJson), "Buffer position should be exactly 5 after a single writeNull");
    }

    @Test
    void writeNull_markReset_noException() {
        // Capacity 10, set mark at position 0, write, then reset
        ByteBuffer buf = ByteBuffer.allocate(10);
        setBuffer(directJson, buf);
        // mark at position 0
        buf.mark();
        // advances to 5
        directJson.writeNull();
        assertEquals(5, buf.position(), "Position after writeNull should be 5");
        // reset should bring us back to 0 without exception
        assertDoesNotThrow(() -> buf.reset(), "reset() should not throw after a successful writeNull");
        assertEquals(0, buf.position(), "Position after reset should be 0");
    }
}
package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_flush_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test so the buffer starts empty
        directJson = new DirectJson();
    }

    /**
     * Returns the private {@code buffer} field of the given {@code DirectJson}.
     */
    private static ByteBuffer getBuffer(DirectJson dj) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            return (ByteBuffer) f.get(dj);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets the private {@code buffer} field to the supplied value via reflection.
     */
    private static void setBuffer(DirectJson dj, ByteBuffer newBuffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(dj, newBuffer);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void flushReturnsBytesWrittenSoFar() {
        // given
        String payload = "hello world";
        // write some known data into the buffer
        directJson.writeRaw(payload);
        // when
        byte[] result = directJson.flush();
        // then
        assertArrayEquals(payload.getBytes(StandardCharsets.UTF_8), result, "flush() should return the exact bytes that were written to the buffer");
    }

    @Test
    void flushClearsBufferSoSubsequentFlushReturnsEmptyArrayIfNothingWritten() {
        // given
        directJson.writeRaw("first");
        byte[] firstFlush = directJson.flush();
        assertArrayEquals("first".getBytes(StandardCharsets.UTF_8), firstFlush, "initial flush should return the written bytes");
        // when: no further writes
        byte[] secondFlush = directJson.flush();
        // then: buffer was cleared by the first flush, so we get an empty array
        assertEquals(0, secondFlush.length, "flush() after a previous flush with no new writes should return an empty array");
    }

    @Test
    void bufferIsReusableAfterFlush() {
        // first write & flush
        directJson.writeRaw("one");
        byte[] first = directJson.flush();
        assertArrayEquals("one".getBytes(StandardCharsets.UTF_8), first);
        // second write & flush
        directJson.writeRaw("two");
        byte[] second = directJson.flush();
        // verify
        assertArrayEquals("two".getBytes(StandardCharsets.UTF_8), second);
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(0, buf.position(), "Buffer must be cleared after second flush");
    }

    /**
     * Flush an empty DirectJson buffer.
     */
    @Test
    void flushEmptyBufferReturnsEmptyArray_andLeavesBufferCleared() {
        // when
        byte[] result = directJson.flush();
        // then
        assertEquals(0, result.length, "Result should be an empty array for an empty buffer");
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(0, buf.position(), "Buffer position must be 0 after flush");
        assertEquals(buf.capacity(), buf.limit(), "Buffer limit must be restored to capacity after flush");
    }

    /**
     * Write a single byte ('a') and flush.
     */
    @Test
    void flushSingleByteReturnsExactlyThatByte() {
        // given
        // writes ASCII 0x61
        directJson.writeRaw('a');
        // when
        byte[] result = directJson.flush();
        // then
        assertArrayEquals(new byte[] { 0x61 }, result, "Result should contain exactly the single written byte");
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(0, buf.position(), "Buffer must be cleared (position 0) after flush");
    }

    /**
     * Write the UTF‑8 bytes of "hello" and flush.
     */
    @Test
    void flushStringHelloReturnsCorrectBytes() {
        // given
        directJson.writeRaw("hello");
        // when
        byte[] result = directJson.flush();
        // then
        byte[] expected = "hello".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, result, "Result must match UTF‑8 bytes of \"hello\"");
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(0, buf.position(), "Buffer must be cleared after flush");
    }

    /**
     * Populate the buffer with ten arbitrary bytes and flush.
     */
    @Test
    void flushTenArbitraryBytesReturnsExactSequence() {
        // given
        byte[] tenBytes = new byte[10];
        for (int i = 0; i < tenBytes.length; i++) {
            // 0,1,2,...,9
            tenBytes[i] = (byte) i;
        }
        directJson.writeRaw(tenBytes);
        // when
        byte[] result = directJson.flush();
        // then
        assertArrayEquals(tenBytes, result, "Result must contain the exact ten‑byte sequence that was written");
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(0, buf.position(), "Buffer position must be 0 after flush");
        assertEquals(buf.capacity(), buf.limit(), "Buffer limit must be reset to capacity after flush");
    }

    /**
     * After a flush that cleared the buffer, a second flush without writes returns empty.
     */
    @Test
    void flushAfterPreviousClearReturnsEmptyArray() {
        // first write & flush
        directJson.writeRaw("first");
        byte[] first = directJson.flush();
        assertArrayEquals("first".getBytes(StandardCharsets.UTF_8), first);
        // second flush without new writes
        byte[] second = directJson.flush();
        // verify
        assertEquals(0, second.length, "Second flush after a clear should return an empty array");
        ByteBuffer buf = getBuffer(directJson);
        assertEquals(0, buf.position(), "Buffer must stay cleared (position 0)");
    }

    /**
     * Directly set the internal buffer to {@code null} and expect NPE on flush.
     */
    @Test
    void flushWhenBufferIsNullThrowsNullPointerException() throws Exception {
        // given: force the private buffer field to null via reflection
        setBuffer(directJson, null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.flush(), "Calling flush() with a null internal buffer should throw NPE");
    }
}

package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

class DirectJson_flush_Test {

    private DirectJson directJson;

    private static class NonEmptyCase {

        final String payload;

        final byte[] expectedBytes;

        NonEmptyCase(String payload, byte[] expectedBytes) {
            this.payload = payload;
            this.expectedBytes = expectedBytes;
        }

        @Override
        public String toString() {
            return payload;
        }
    }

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
     * Helper to obtain the private {@code buffer} field via reflection.
     */
    private static ByteBuffer getInternalBuffer(DirectJson instance) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        return (ByteBuffer) bufferField.get(instance);
    }

    static Stream<NonEmptyCase> nonEmptyCases() {
        return Stream.of(new NonEmptyCase("hello", "hello".getBytes(StandardCharsets.UTF_8)), // ©
        new NonEmptyCase("\u00A9", "\u00A9".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("flush() returns the bytes that were written and clears the buffer")
    void testFlushReturnsWrittenBytesAndClearsBuffer() {
        // given
        String payload = "test payload";
        // write some data into the internal buffer
        directJson.writeRaw(payload);
        // when
        byte[] result = directJson.flush();
        // then
        assertArrayEquals(payload.getBytes(StandardCharsets.UTF_8), result, "flush() should return the exact bytes that were written");
        // and when flushing again without writing new data
        byte[] secondResult = directJson.flush();
        // then the buffer should have been cleared, resulting in an empty array
        assertEquals(0, secondResult.length, "After a flush the buffer must be cleared, so a subsequent flush returns an empty array");
    }

    @Test
    @DisplayName("flush() after multiple writes returns concatenated bytes")
    void testFlushAfterMultipleWrites() {
        // given
        directJson.writeRaw("first");
        directJson.writeRaw(" ");
        directJson.writeRaw("second");
        // when
        byte[] result = directJson.flush();
        // then
        String expected = "first second";
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "flush() should concatenate all written fragments in order");
    }

    @Test
    @DisplayName("flush() on a newly created DirectJson returns an empty array")
    void testFlushOnEmptyBuffer() {
        // when
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "A fresh DirectJson with no writes should flush to an empty array");
    }

    @Test
    @DisplayName("subsequent flushes after new writes return only the newly written data")
    void testSubsequentFlushes() {
        // first write & flush
        directJson.writeRaw("alpha");
        byte[] first = directJson.flush();
        assertArrayEquals("alpha".getBytes(StandardCharsets.UTF_8), first);
        // second write & flush
        directJson.writeRaw("beta");
        byte[] second = directJson.flush();
        assertArrayEquals("beta".getBytes(StandardCharsets.UTF_8), second);
    }

    @ParameterizedTest(name = "{index} => payload=''{0}''")
    @MethodSource("nonEmptyCases")
    @DisplayName("flush() returns correct bytes and clears buffer for non‑empty payloads")
    void testFlushNonEmptyBuffer(NonEmptyCase testCase) throws Exception {
        // Populate buffer directly using the public writeRaw(String) API.
        // This guarantees the same encoding (UTF‑8) that flush() will later read.
        directJson.writeRaw(testCase.payload);
        // Verify internal position before flush (should be > 0)
        ByteBuffer bufBefore = getInternalBuffer(directJson);
        assertTrue(bufBefore.position() > 0, "Buffer should contain data before flush");
        // Flush and verify returned bytes
        byte[] result = directJson.flush();
        assertArrayEquals(testCase.expectedBytes, result, "flush() should return the exact UTF‑8 representation of the payload");
        // After flush the buffer must be cleared (position == 0)
        ByteBuffer bufAfter = getInternalBuffer(directJson);
        assertEquals(0, bufAfter.position(), "Buffer position must be 0 after flush, indicating it was cleared");
    }

    @Test
    @DisplayName("flush() on a never‑written buffer returns empty array and leaves buffer cleared")
    void testFlushEmptyBufferInitially() throws Exception {
        // Ensure buffer has never been written to
        ByteBuffer buf = getInternalBuffer(directJson);
        assertEquals(0, buf.position(), "Initial buffer position should be 0");
        byte[] result = directJson.flush();
        assertNotNull(result);
        assertEquals(0, result.length, "Flushing an empty buffer should yield an empty array");
        // Buffer must still be cleared
        assertEquals(0, buf.position(), "Buffer position must remain 0 after flushing empty buffer");
    }

    @Test
    @DisplayName("second consecutive flush without writes returns empty array")
    void testSecondFlushWithoutNewWrites() throws Exception {
        // First flush on a fresh instance (empty)
        directJson.flush();
        // Second flush immediately after
        byte[] secondResult = directJson.flush();
        assertNotNull(secondResult);
        assertEquals(0, secondResult.length, "Consecutive flushes on an empty buffer should return empty arrays");
    }

    @Test
    @DisplayName("flush() returns full capacity array when buffer is completely filled")
    void testFlushWhenBufferIsFull() throws Exception {
        // Replace the internal buffer with a known‑size buffer (e.g., 32 bytes)
        int capacity = 32;
        ByteBuffer customBuffer = ByteBuffer.allocate(capacity);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, customBuffer);
        // Fill the buffer completely with dummy data (ASCII 'x')
        byte[] filler = new byte[capacity];
        for (int i = 0; i < capacity; i++) {
            filler[i] = 'x';
        }
        // Directly write into the buffer to avoid any size checks that writeRaw may perform
        customBuffer.put(filler);
        assertEquals(capacity, customBuffer.position(), "Custom buffer should be exactly full before flush");
        // Flush and verify the returned array length matches the capacity
        byte[] result = directJson.flush();
        assertEquals(capacity, result.length, "When the buffer is full, flush() should return an array whose length equals the capacity");
        assertArrayEquals(filler, result, "The flushed bytes must match the data that filled the buffer");
        // Buffer must be cleared for subsequent writes
        ByteBuffer afterFlush = getInternalBuffer(directJson);
        assertEquals(0, afterFlush.position(), "Buffer must be cleared (position == 0) after flushing a full buffer");
    }

    @Test
    @DisplayName("flush() returns a copy; mutating the returned array does not affect internal state")
    void testFlushReturnsIndependentCopy() throws Exception {
        String payload = "test";
        directJson.writeRaw(payload);
        byte[] firstResult = directJson.flush();
        // Mutate the returned array
        firstResult[0] = 0;
        // Flush again without any new writes – should be empty, proving the internal buffer was not linked
        byte[] secondResult = directJson.flush();
        assertEquals(0, secondResult.length, "After mutating the first result, a second flush without writes must still be empty");
    }
}

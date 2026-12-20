package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeQuote_Test {

    private DirectJson directJson;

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
        // The actual implementation may differ, but we assert the expected sequence.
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

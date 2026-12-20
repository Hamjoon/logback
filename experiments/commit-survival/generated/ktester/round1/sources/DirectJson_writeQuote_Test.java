package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

class DirectJson_writeQuote_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the private {@code buffer} field.
     */
    private static void injectBuffer(DirectJson instance, ByteBuffer buffer) {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(instance, buffer);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to inject ByteBuffer into DirectJson", e);
        }
    }

    /**
     * Helper that reads the current position of the private {@code buffer} field.
     */
    private static int getBufferPosition(DirectJson instance) {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) bufferField.get(instance);
            return buf.position();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to read buffer position from DirectJson", e);
        }
    }

    @Test
    @DisplayName("writeQuote() should write a single double‑quote character to the buffer")
    void testWriteQuoteWritesSingleQuote() {
        // given
        // inject a buffer with enough capacity
        injectBuffer(directJson, ByteBuffer.allocate(10));
        // when
        directJson.writeQuote();
        // then
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length > 0, "Resulting byte array should contain at least one byte");
        assertEquals('"', (char) result[0], "The first byte should be the double‑quote character");
    }

    @Test
    @DisplayName("writeQuote() called multiple times should append quotes in order")
    void testWriteQuoteMultipleCallsAppendQuotes() {
        // given
        injectBuffer(directJson, ByteBuffer.allocate(10));
        // when
        // first quote
        directJson.writeQuote();
        // second quote
        directJson.writeQuote();
        // third quote
        directJson.writeQuote();
        // then
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertEquals(3, result.length, "Three quotes should have been written");
        for (int i = 0; i < result.length; i++) {
            assertEquals('"', (char) result[i], "Byte at position " + i + " should be the double‑quote character");
        }
    }

    @ParameterizedTest(name = "[{index}] writeQuote called {0} time(s)")
    @CsvSource({ // one call -> position 1
    "1, 1", // two calls -> position 2
    "2, 2" })
    @DisplayName("writeQuote - normal operation (buffer contains expected quotes & position)")
    void testWriteQuoteNormalOperation(int callCount, int expectedPosition) {
        // -------------------------------------------------
        // given: a DirectJson with a fresh ByteBuffer of capacity 10
        // -------------------------------------------------
        ByteBuffer buffer = ByteBuffer.allocate(10);
        injectBuffer(directJson, buffer);
        // -------------------------------------------------
        // when: writeQuote() is invoked 'callCount' times
        // -------------------------------------------------
        for (int i = 0; i < callCount; i++) {
            directJson.writeQuote();
        }
        // -------------------------------------------------
        // then: the buffer should contain exactly 'callCount' quote bytes
        // -------------------------------------------------
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() must not return null");
        assertEquals(callCount, result.length, "Byte array length should match the number of writeQuote() invocations");
        for (int i = 0; i < result.length; i++) {
            assertEquals('"', (char) result[i], "Byte at index " + i + " should be the double‑quote character (0x22)");
        }
        // -------------------------------------------------
        // and: the internal ByteBuffer position must be advanced accordingly
        // -------------------------------------------------
        int actualPosition = getBufferPosition(directJson);
        assertEquals(expectedPosition, actualPosition, "Buffer position should be advanced to " + expectedPosition);
    }
}

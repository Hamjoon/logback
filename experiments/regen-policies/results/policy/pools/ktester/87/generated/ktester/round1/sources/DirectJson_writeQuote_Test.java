package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeQuote_Test {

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

    @Test
    void writeQuote_writesSingleQuoteByte() {
        // given – DirectJson instance is ready (setup in @BeforeEach)
        // when
        directJson.writeQuote();
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertEquals(1, result.length, "Exactly one byte should have been written");
        assertEquals('"', (char) result[0], "The written byte should be the double‑quote character");
    }

    /**
     * Error case – the internal {@code buffer} field is deliberately set to {@code null}
     * via reflection. A call to {@code writeQuote()} must throw a {@link NullPointerException}
     * because {@code buffer.put(...)} is executed on a null reference.
     */
    @Test
    void writeQuote_nullBuffer_throwsNullPointerException() throws Exception {
        // Arrange: force the private buffer field to be null
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        // Act & Assert
        Executable callWriteQuote = () -> directJson.writeQuote();
        assertThrows(NullPointerException.class, callWriteQuote, "writeQuote() should throw NullPointerException when buffer is null");
    }

    /**
     * Edge case – the buffer has no remaining space (position == limit).
     * Invoking {@code writeQuote()} must propagate the {@link BufferOverflowException}
     * thrown by {@code ByteBuffer.put(...)}.
     */
    @Test
    void writeQuote_bufferOverflow_throwsBufferOverflowException() throws Exception {
        // Arrange: create a zero‑remaining buffer (capacity 1, position already at limit)
        ByteBuffer fullBuffer = ByteBuffer.allocate(1);
        // now remaining() == 0
        fullBuffer.position(1);
        // Inject the prepared buffer via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, fullBuffer);
        // Act & Assert
        Executable callWriteQuote = () -> directJson.writeQuote();
        assertThrows(BufferOverflowException.class, callWriteQuote, "writeQuote() should propagate BufferOverflowException when buffer is full");
    }
}

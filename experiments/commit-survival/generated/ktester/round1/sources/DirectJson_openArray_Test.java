package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.util.stream.Stream;

class DirectJson_openArray_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        directJson = new DirectJson();
    }

    /**
     * Sets the private {@code buffer} field of the {@link DirectJson} instance.
     *
     * @param buffer the {@link ByteBuffer} to inject (may be {@code null})
     */
    private void injectBuffer(ByteBuffer buffer) {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(directJson, buffer);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject buffer via reflection", e);
        }
    }

    /**
     * Retrieves the private {@code buffer} field from the {@link DirectJson}
     * instance for verification purposes.
     *
     * @return the injected {@link ByteBuffer}
     */
    private ByteBuffer getInjectedBuffer() {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            return (ByteBuffer) bufferField.get(directJson);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to read buffer via reflection", e);
        }
    }

    /**
     * Supplies arguments for the parameterised overflow‑related tests.
     * Each element is a {@code ByteBuffer} configured for a specific edge case.
     */
    private static Stream<ByteBuffer> overflowBuffers() {
        // Full buffer (capacity 1, position == limit)
        ByteBuffer full = ByteBuffer.allocate(1);
        full.position(1);
        // Read‑only buffer (capacity 10)
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        // Null buffer is represented by a special marker (null) – handled separately
        return Stream.of(full, readOnly);
    }

    @Test
    void openArray_writesSingleOpenBracket() {
        // given
        // (directJson is already instantiated)
        // when
        directJson.openArray();
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "Resulting byte array should not be null");
        assertTrue(result.length >= 1, "Resulting byte array should contain at least one byte");
        assertEquals('[', (char) result[0], "First byte should be the '[' character");
    }

    @Test
    void openArray_multipleCalls_appendOpenBrackets() {
        // given
        // (directJson is already instantiated)
        // when
        directJson.openArray();
        // second call
        directJson.openArray();
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "Resulting byte array should not be null");
        assertEquals(2, result.length, "Two calls should produce two bytes");
        assertEquals('[', (char) result[0], "First byte should be '['");
        assertEquals('[', (char) result[1], "Second byte should be '['");
    }

    @Test
    @DisplayName("Normal operation – buffer has sufficient space")
    void openArray_normalOperation_bufferHasSpace() {
        // given: a writable ByteBuffer with capacity 10, position = 0
        ByteBuffer buffer = ByteBuffer.allocate(10);
        injectBuffer(buffer);
        // when
        directJson.openArray();
        // then
        ByteBuffer injected = getInjectedBuffer();
        assertEquals(1, injected.position(), "Buffer position should be incremented by 1 after writing '['");
        assertEquals((byte) '[', injected.get(0), "Byte at index 0 must be the '[' character (0x5B)");
    }

    @Test
    @DisplayName("Buffer overflow – no remaining space")
    void openArray_bufferOverflow_throwsException() {
        // given: a ByteBuffer of capacity 1 whose position is already at the limit
        ByteBuffer buffer = ByteBuffer.allocate(1);
        // now remaining() == 0
        buffer.position(1);
        injectBuffer(buffer);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.openArray(), "Calling openArray() with a full buffer must throw BufferOverflowException");
    }

    @Test
    @DisplayName("Null buffer – internal buffer not initialised")
    void openArray_nullBuffer_throwsNPE() {
        // given: the private buffer field stays null (default state)
        injectBuffer(null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openArray(), "Calling openArray() when buffer is null must throw NullPointerException");
    }

    @Test
    @DisplayName("Read‑only buffer – buffer does not allow writes")
    void openArray_readOnlyBuffer_throwsReadOnlyException() {
        // given: a read‑only ByteBuffer
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        injectBuffer(readOnly);
        // when / then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.openArray(), "Calling openArray() on a read‑only buffer must throw ReadOnlyBufferException");
    }

    @ParameterizedTest(name = "openArray throws appropriate exception for edge‑case buffer")
    @MethodSource("overflowBuffers")
    void openArray_edgeCaseBuffers_throwExpectedException(ByteBuffer edgeBuffer) {
        injectBuffer(edgeBuffer);
        Class<? extends Throwable> expectedException = edgeBuffer.isReadOnly() ? ReadOnlyBufferException.class : BufferOverflowException.class;
        assertThrows(expectedException, () -> directJson.openArray(), () -> "Expected " + expectedException.getSimpleName() + " for buffer: " + edgeBuffer);
    }
}

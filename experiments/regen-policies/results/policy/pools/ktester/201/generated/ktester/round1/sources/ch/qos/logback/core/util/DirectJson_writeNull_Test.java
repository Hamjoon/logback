package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNull_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // DirectJson creates its own direct ByteBuffer, but we will replace it via reflection
        // in each test to control capacity and state.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        directJson = null;
    }

    /**
     * Replaces the private {@code buffer} field of the {@link DirectJson}
     * instance with the supplied {@link ByteBuffer} using reflection.
     *
     * @param buffer the buffer to inject (may be {@code null})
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
     * Provides test data for normal operation scenarios.
     *
     * @return a stream of arguments: buffer capacity, expected byte array description
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// sufficient capacity (10 bytes)
        Arguments.of(10, new byte[] { 'n', 'u', 'l', 'l', ',' }), // exact capacity (5 bytes)
        Arguments.of(5, new byte[] { 'n', 'u', 'l', 'l', ',' }));
    }

    @Test
    @DisplayName("writeNull() should write \"null,\" to the buffer")
    void testWriteNullWritesNullAndSeparator() {
        // given – the DirectJson instance is freshly created (setup in @BeforeEach)
        // when
        directJson.writeNull();
        // obtain the bytes written so far
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { 'n', 'u', 'l', 'l', ',' };
        assertArrayEquals(expected, actual, "writeNull() must produce the byte sequence for \"null,\"");
    }

    @Test
    @DisplayName("writeNull() can be called repeatedly and appends correctly")
    void testWriteNullMultipleCalls() {
        // given – a buffer large enough for two calls
        injectBuffer(ByteBuffer.allocate(10));
        // when – call twice
        directJson.writeNull();
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { // first call
        'n', // first call
        'u', // first call
        'l', // first call
        'l', // first call
        ',', // second call
        'n', // second call
        'u', // second call
        'l', // second call
        'l', // second call
        ',' };
        assertArrayEquals(expected, actual, "Multiple calls to writeNull() should concatenate the expected sequences");
    }

    @ParameterizedTest(name = "writeNull() with buffer capacity {0} should produce \"null,\"")
    @MethodSource("normalOperationProvider")
    @DisplayName("writeNull() writes \"null,\" with sufficient or exact capacity")
    void testWriteNullNormalOperation(int capacity, byte[] expected) {
        // given – inject a ByteBuffer of the requested capacity
        injectBuffer(ByteBuffer.allocate(capacity));
        // when
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        assertArrayEquals(expected, actual, () -> "With capacity " + capacity + " the buffer must contain the bytes for \"null,\"");
    }

    @Test
    @DisplayName("writeNull() throws BufferOverflowException when buffer capacity is 4")
    void testWriteNullInsufficientCapacity() {
        // given – buffer smaller than the 5 bytes required
        injectBuffer(ByteBuffer.allocate(4));
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.writeNull(), "A buffer of capacity 4 must cause BufferOverflowException");
    }

    @Test
    @DisplayName("writeNull() throws BufferOverflowException when only 1 byte remains")
    void testWriteNullInsufficientRemainingSpace() {
        // given – allocate 6 bytes, pre‑fill 5 bytes so that only 1 byte is left
        ByteBuffer buf = ByteBuffer.allocate(6);
        // Fill 5 bytes (any content) to move position to 5
        for (int i = 0; i < 5; i++) {
            buf.put((byte) 0);
        }
        // At this point remaining() == 1
        injectBuffer(buf);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.writeNull(), "With only 1 byte remaining, writeNull() must raise BufferOverflowException");
    }

    @Test
    @DisplayName("writeNull() throws NullPointerException when internal buffer is null")
    void testWriteNullNullInternalBuffer() {
        // given – explicitly set the internal buffer to null
        injectBuffer(null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeNull(), "Calling writeNull() with a null internal buffer should throw NullPointerException");
    }
}
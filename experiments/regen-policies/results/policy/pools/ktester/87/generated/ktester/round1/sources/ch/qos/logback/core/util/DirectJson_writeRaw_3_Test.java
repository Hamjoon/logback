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
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_3_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required but keeps the pattern clear
        directJson = null;
    }

    /**
     * Injects a {@link ByteBuffer} into the private {@code buffer} field of the
     * {@link DirectJson} instance using reflection.
     *
     * @param capacity the capacity of the buffer to allocate
     */
    private void injectBuffer(int capacity) {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(directJson, ByteBuffer.allocate(capacity));
        } catch (ReflectiveOperationException e) {
            fail("Failed to inject ByteBuffer via reflection", e);
        }
    }

    /**
     * Retrieves the underlying byte array from the internal buffer by calling
     * {@link DirectJson#flush()}. The {@code flush()} method is assumed to return
     * the bytes that have been written so far.
     *
     * @return the flushed byte array
     */
    private byte[] flushBuffer() {
        return directJson.flush();
    }

    /**
     * Provides test data for the {@code writeRaw_char_basic} group.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the character to write</li>
     *   <li>the expected byte value after casting to {@code byte}</li>
     *   <li>a short description for readability</li>
     * </ul>
     */
    private static Stream<Arguments> basicCharProvider() {
        return Stream.of(Arguments.of('A', (byte) 'A', "ASCII character 'A' (0x41)"), Arguments.of('\u00FF', (byte) '\u00FF', "Extended character \\u00FF (0xFF)"), Arguments.of('\u1234', (byte) '\u1234', "Non‑ASCII character \\u1234 (low byte 0x34)"), Arguments.of('\u0000', (byte) '\u0000', "Null character \\u0000 (0x00)"));
    }

    /**
     * Verifies that {@link DirectJson#writeRaw(char)} stores the low‑order byte of the
     * supplied character into the internal buffer. The {@link DirectJson#flush()}
     * method is used to retrieve the written bytes without accessing the private
     * {@code ByteBuffer} field directly.
     */
    @Test
    void writeRaw_char_writesCorrectByte() {
        // given – ensure a buffer is present (the original DirectJson may allocate one lazily,
        // but we make the test independent of that implementation detail)
        injectBuffer(10);
        // ASCII character 65
        char input = 'A';
        // DirectJson writes the low‑order byte
        byte expected = (byte) input;
        // when
        directJson.writeRaw(input);
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length > 0, "Resulting byte array should contain at least one element");
        assertEquals(expected, result[0], "The first byte written by writeRaw(char) should match the low‑order byte of the input character");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicCharProvider")
    void writeRaw_char_basic(char input, byte expectedByte, String description) {
        // given – a buffer large enough for a single byte
        injectBuffer(10);
        // when
        directJson.writeRaw(input);
        byte[] result = flushBuffer();
        // then
        assertNotNull(result, "flush() must not return null");
        assertEquals(1, result.length, "Exactly one byte should have been written");
        assertEquals(expectedByte, result[0], () -> "Byte written for " + description + " does not match expected low‑order byte");
    }

    @Test
    @DisplayName("writeRaw_char_buffer_overflow – second write should throw BufferOverflowException")
    void writeRaw_char_buffer_overflow() {
        // given – a buffer that can hold only one byte
        injectBuffer(1);
        // first write succeeds
        directJson.writeRaw('X');
        // when / then – second write must overflow
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw('Y'), "Writing a second byte into a capacity‑1 buffer should throw BufferOverflowException");
    }

    @Test
    @DisplayName("writeRaw_char_null_buffer – invoking writeRaw when buffer is null throws NPE")
    void writeRaw_char_null_buffer()throws Exception {
        // given – explicitly set the internal buffer to null (the default state may be non‑null)
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeRaw('A'), "Calling writeRaw with a null internal buffer should throw NullPointerException");
    }

    @Test
    @DisplayName("writeRaw_char_null_character – writes a zero byte")
    void writeRaw_char_null_character() {
        injectBuffer(5);
        directJson.writeRaw('\u0000');
        byte[] result = flushBuffer();
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals((byte) 0x00, result[0], "Null character should be stored as byte 0x00");
    }
}
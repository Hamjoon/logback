package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_3_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test – the internal buffer will be set later via reflection
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy
        directJson = null;
    }

    /* --------------------------------------------------------------
     * Helper to inject a ByteBuffer into DirectJson.private buffer field.
     * -------------------------------------------------------------- */
    private static void injectBuffer(DirectJson target, ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(target, buffer);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideCharAndExpectedByte() {
        return Stream.of(// basic functionality
        // ASCII
        Arguments.of('A', (byte) 65), // 256 → low byte 0
        Arguments.of('\u0100', (byte) 0), // max char → 0xFF → -1
        Arguments.of('\uFFFF', (byte) -1), // lower boundary
        // null char
        Arguments.of('\u0000', (byte) 0), // highest 7‑bit ASCII
        Arguments.of('\u007F', (byte) 127), // signed‑byte overflow
        // 128 → 0x80 → -128
        Arguments.of('\u0080', (byte) -128), // 255 → 0xFF → -1
        Arguments.of('\u00FF', (byte) -1), // 257 → low byte 0x01
        Arguments.of('\u0101', (byte) 1), // surrogate / high‑range characters
        // high‑surrogate low byte 0x00
        Arguments.of('\uD800', (byte) 0), // duplicate for completeness
        Arguments.of('\uFFFF', (byte) -1));
    }

    /**
     * Verify that writing a normal ASCII character stores the correct byte.
     */
    @Test
    void writeRaw_asciiCharacter_writtenCorrectly() {
        // given
        // ASCII 65
        char input = 'A';
        // when
        directJson.writeRaw(input);
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertEquals(1, result.length, "Exactly one byte should be written");
        assertEquals((byte) input, result[0], "The byte stored must be the low‑order byte of the character");
    }

    /**
     * Verify that writing a character whose code point is larger than 255
     * results in only the low‑order byte being stored (as per the cast in
     * DirectJson.writeRaw(char)).
     */
    @Test
    void writeRaw_nonAsciiCharacter_writtenLowOrderByteOnly() {
        // given
        // Unicode code point 256, low‑order byte is 0
        char input = '\u0100';
        // when
        directJson.writeRaw(input);
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertEquals(1, result.length, "Exactly one byte should be written");
        assertEquals((byte) input, result[0], "Only the low‑order byte of the character should be stored");
    }

    /* --------------------------------------------------------------
     * Parameterized tests covering basic, boundary and overflow‑byte
     * behaviours of writeRaw(char).
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => chr={0}, expectedByte={1}")
    @MethodSource("provideCharAndExpectedByte")
    void writeRaw_variousCharacters_writtenCorrectByte(char chr, byte expected) {
        // GIVEN a DirectJson with a sufficiently large writable buffer
        injectBuffer(directJson, ByteBuffer.allocate(10));
        // WHEN we write the character
        directJson.writeRaw(chr);
        byte[] result = directJson.flush();
        // THEN the buffer contains exactly one byte equal to the low‑order byte of the char
        assertNotNull(result, "flush() must not return null");
        assertEquals(1, result.length, "Exactly one byte should be written");
        assertEquals(expected, result[0], () -> String.format("Char '\\u%04X' should be stored as byte %d", (int) chr, expected));
    }

    /* --------------------------------------------------------------
     * Sequential writes – ensure that multiple calls append correctly.
     * -------------------------------------------------------------- */
    @Test
    void writeRaw_sequentialWrites_appendsBytesInOrder() {
        // GIVEN a buffer large enough for three bytes
        injectBuffer(directJson, ByteBuffer.allocate(10));
        // WHEN three characters are written in succession
        // 65
        directJson.writeRaw('A');
        // 66
        directJson.writeRaw('B');
        // 0
        directJson.writeRaw('\u0100');
        byte[] result = directJson.flush();
        // THEN the buffer contains the expected sequence
        assertNotNull(result);
        assertArrayEquals(new byte[] { 65, 66, 0 }, result, "Sequential writes should produce bytes [65, 66, 0]");
    }

    /* --------------------------------------------------------------
     * Buffer overflow – the internal ByteBuffer has no remaining capacity.
     * -------------------------------------------------------------- */
    @Test
    void writeRaw_bufferOverflow_throwsBufferOverflowException() {
        // GIVEN a zero‑capacity buffer (any put will overflow)
        injectBuffer(directJson, ByteBuffer.allocate(0));
        // WHEN/THEN the call propagates BufferOverflowException
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw('X'), "Writing to a full buffer must throw BufferOverflowException");
    }

    /* --------------------------------------------------------------
     * Null buffer – DirectJson instantiated without initializing its buffer.
     * -------------------------------------------------------------- */
    @Test
    void writeRaw_nullBuffer_throwsNullPointerException() {
        // GIVEN: directJson.buffer is left null (default state)
        // WHEN/THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> directJson.writeRaw('A'), "Calling writeRaw on a DirectJson with a null buffer should throw NPE");
    }

    /* --------------------------------------------------------------
     * Read‑only buffer – attempts to write must raise ReadOnlyBufferException.
     * -------------------------------------------------------------- */
    @Test
    void writeRaw_readOnlyBuffer_throwsReadOnlyBufferException() {
        // GIVEN a read‑only buffer with capacity > 0
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        injectBuffer(directJson, readOnly);
        // WHEN/THEN the operation fails with ReadOnlyBufferException
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw('A'), "Writing to a read‑only ByteBuffer must throw ReadOnlyBufferException");
    }
}

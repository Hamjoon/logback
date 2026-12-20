package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ReadOnlyBufferException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_3_Test {

    private DirectJson directJson;

    /**
     * Cached reflection Field for the private {@code buffer}.
     */
    private static Field bufferField;

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required; the DirectJson instance will be GC‑ed
        directJson = null;
    }

    /**
     * Injects the given {@link ByteBuffer} into the DirectJson instance.
     */
    private void setInternalBuffer(ByteBuffer buf) throws IllegalAccessException {
        bufferField.set(directJson, buf);
    }

    /**
     * Retrieves the current internal ByteBuffer (used for assertions).
     */
    private ByteBuffer getInternalBuffer() throws IllegalAccessException {
        return (ByteBuffer) bufferField.get(directJson);
    }

    /**
     * Supplies test data for {@link #writeRaw_TruncationAbove255(char, byte)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> truncationProvider() {
        return Stream.of(// '\u0100' == 256 -> low byte 0x00
        org.junit.jupiter.params.provider.Arguments.of('\u0100', (byte) 0x00), // '\uFFFF' == 65535 -> low byte 0xFF (signed -1)
        org.junit.jupiter.params.provider.Arguments.of('\uFFFF', (byte) 0xFF));
    }

    @Test
    void writeRaw_char_writesCorrectByte() {
        // given
        char inputChar = 'Z';
        // when
        directJson.writeRaw(inputChar);
        byte[] output = directJson.flush();
        // then
        assertNotNull(output, "flush() should not return null");
        assertTrue(output.length > 0, "Output byte array should contain at least one element");
        assertEquals((byte) inputChar, output[0], "The first byte written should match the byte representation of the input char");
    }

    @Test
    @DisplayName("writeRaw(char) writes a simple ASCII character")
    void writeRaw_AsciiCharacter() throws Exception {
        // given
        // 0x41
        char input = 'A';
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(buf);
        // when
        directJson.writeRaw(input);
        // then
        ByteBuffer after = getInternalBuffer();
        assertEquals((byte) input, after.get(0), "The buffer should contain the low‑order byte of the character");
    }

    @Test
    @DisplayName("writeRaw(char) writes a character at the byte boundary 0xFF")
    void writeRaw_ByteBoundary255() throws Exception {
        // given
        // 255
        char input = '\u00FF';
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(buf);
        // when
        directJson.writeRaw(input);
        // then
        ByteBuffer after = getInternalBuffer();
        assertEquals((byte) 0xFF, after.get(0), "Byte value 0xFF should be stored as -1 in a signed byte");
    }

    /**
     * Parameterised test for characters whose code points are larger than 255.
     * Only the low‑order 8 bits are kept.
     */
    @ParameterizedTest(name = "{index}: char {0} → expected byte {1}")
    @MethodSource("truncationProvider")
    @DisplayName("writeRaw(char) truncates characters above 255 to the low‑order byte")
    void writeRaw_TruncationAbove255(char input, byte expected) throws Exception {
        // given
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(buf);
        // when
        directJson.writeRaw(input);
        // then
        ByteBuffer after = getInternalBuffer();
        assertEquals(expected, after.get(0), () -> String.format("Character 0x%04X should be truncated to 0x%02X", (int) input, expected));
    }

    @Test
    @DisplayName("writeRaw(char) throws BufferOverflowException when the buffer is full")
    void writeRaw_BufferOverflow() throws Exception {
        // given: a buffer of capacity 1 that is already filled
        ByteBuffer full = ByteBuffer.allocate(1);
        // position now equals capacity
        full.put((byte) 0x00);
        setInternalBuffer(full);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw('X'), "Writing to a full buffer must raise BufferOverflowException");
    }

    @Test
    @DisplayName("writeRaw(char) throws NullPointerException when internal buffer is null")
    void writeRaw_NullBuffer() throws Exception {
        // given: ensure the private buffer field is null (default state)
        setInternalBuffer(null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeRaw('A'), "Calling writeRaw with a null internal buffer should throw NPE");
    }

    @Test
    @DisplayName("writeRaw(char) throws ReadOnlyBufferException when buffer is read‑only")
    void writeRaw_ReadOnlyBuffer() throws Exception {
        // given: a read‑only ByteBuffer
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        setInternalBuffer(readOnly);
        // when / then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw('B'), "Attempting to write to a read‑only buffer must raise ReadOnlyBufferException");
    }
}

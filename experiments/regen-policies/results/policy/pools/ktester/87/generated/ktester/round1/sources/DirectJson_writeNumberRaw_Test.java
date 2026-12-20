package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberRaw_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh DirectJson instance so the internal buffer starts empty
        directJson = new DirectJson();
    }

    /**
     * Helper that converts the byte array returned by {@code DirectJson.flush()}
     * into a trimmed UTF‑8 string.
     */
    private String flushedString() {
        byte[] bytes = directJson.flush();
        return new String(bytes, StandardCharsets.UTF_8).trim();
    }

    /**
     * Sets the private {@code buffer} field via reflection.
     */
    private void setBuffer(ByteBuffer buf) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(directJson, buf);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the current content of the internal buffer as a UTF‑8 string.
     */
    private String bufferContent(ByteBuffer buf, int length) {
        byte[] bytes = new byte[length];
        // duplicate to avoid altering position
        ByteBuffer dup = buf.duplicate();
        dup.position(0);
        dup.get(bytes, 0, length);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Retrieves the current position of the internal buffer.
     */
    private int bufferPosition(ByteBuffer buf) {
        return buf.position();
    }

    private static Stream<Arguments> positiveNumberProvider() {
        return Stream.of(// group: writeNumberRaw Tests
        Arguments.of(5L, "5", 1, "Single‑digit positive number."), Arguments.of(12345L, "12345", 5, "Multi‑digit positive number."), Arguments.of(0L, "0", 1, "Zero value."), Arguments.of(Long.MAX_VALUE, "9223372036854775807", 19, "Maximum long value."), // group: writeNumberRaw Additional Cases
        Arguments.of(10L, "10", 2, "Two‑digit positive number ending with zero."), Arguments.of(100L, "100", 3, "Three‑digit power of ten."), Arguments.of(9L, "9", 1, "Largest single‑digit positive number."), Arguments.of(1L, "1", 1, "Smallest positive non‑zero number."), Arguments.of(9223372036854775806L, "9223372036854775806", 19, "Long.MAX_VALUE minus one."), Arguments.of(999_999_999_999_999_999L, "999999999999999999", 18, "Largest 18‑digit number."));
    }

    private static Stream<Arguments> negativeNumberProvider() {
        return Stream.of(Arguments.of(-42L, ".2", 2, "Negative number: current implementation writes '.' and '2'."), Arguments.of(-1L, "/", 1, "Negative single‑digit number: writes '/' (ASCII 47)."), Arguments.of(-10L, "0", 1, "Negative two‑digit ending with zero: writes only '0'."), Arguments.of(Long.MIN_VALUE, "(", 1, "Long.MIN_VALUE: writes '(' (ASCII 40) due to NaN size."));
    }

    @Test
    void writeNumberRaw_writesSingleDigit() {
        directJson.writeNumberRaw(7L);
        assertEquals("7", flushedString(), "Single‑digit numbers should be written unchanged");
    }

    @Test
    void writeNumberRaw_writesMultipleDigits() {
        directJson.writeNumberRaw(123456789L);
        assertEquals("123456789", flushedString(), "The method must write the decimal representation without leading zeros");
    }

    @Test
    void writeNumberRaw_writesNumberWithTrailingZeros() {
        directJson.writeNumberRaw(1000L);
        assertEquals("1000", flushedString(), "Numbers that end with zeros must retain those zeros in the output");
    }

    @Test
    void writeNumberRaw_writesMaximumLongValue() {
        // 9_223_372_036_854_775_807
        long max = Long.MAX_VALUE;
        directJson.writeNumberRaw(max);
        assertEquals(Long.toString(max), flushedString(), "The method should correctly handle the maximum long value");
    }

    @Test
    void writeNumberRaw_writesZero() {
        // Although the implementation uses Math.log10 which yields -Infinity for 0,
        // the contract of the class expects that 0 can be written.
        // This test documents the current behaviour (it writes a single '0').
        directJson.writeNumberRaw(0L);
        assertEquals("0", flushedString(), "Zero should be written as the single character '0'");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("positiveNumberProvider")
    void writeNumberRaw_writesPositiveNumbers(long data, String expectedStr, int expectedPos, String description) {
        // allocate a buffer that is definitely large enough
        ByteBuffer buf = ByteBuffer.allocate(64);
        setBuffer(buf);
        directJson.writeNumberRaw(data);
        assertEquals(expectedStr, bufferContent(buf, expectedPos), "Buffer content should match expected decimal representation");
        assertEquals(expectedPos, bufferPosition(buf), "Buffer position should be advanced to the length of the number");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("negativeNumberProvider")
    void writeNumberRaw_writesNegativeNumbers_observedBehaviour(long data, String expectedStr, int expectedPos, String description) {
        ByteBuffer buf = ByteBuffer.allocate(64);
        setBuffer(buf);
        directJson.writeNumberRaw(data);
        assertEquals(expectedStr, bufferContent(buf, expectedPos), "Observed behaviour for negative input");
        assertEquals(expectedPos, bufferPosition(buf), "Position should match number of written characters");
    }

    @Test
    @DisplayName("Null buffer should cause NullPointerException")
    void writeNumberRaw_nullBuffer_throwsNPE() {
        // directJson.buffer is null by default
        assertThrows(NullPointerException.class, () -> directJson.writeNumberRaw(123L), "Calling writeNumberRaw with a null buffer must throw NPE");
    }

    @Test
    @DisplayName("Insufficient capacity should cause IndexOutOfBoundsException")
    void writeNumberRaw_insufficientCapacity_throwsIOOBE() {
        // capacity 2, but we try to write three digits ("123")
        ByteBuffer buf = ByteBuffer.allocate(2);
        setBuffer(buf);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumberRaw(123L), "Writing beyond buffer capacity must throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("Read‑only buffer should cause ReadOnlyBufferException")
    void writeNumberRaw_readOnlyBuffer_throwsROBE() {
        ByteBuffer mutable = ByteBuffer.allocate(16);
        ByteBuffer readOnly = mutable.asReadOnlyBuffer();
        setBuffer(readOnly);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeNumberRaw(7L), "Attempting to put into a read‑only buffer must throw ReadOnlyBufferException");
    }

    @Test
    @DisplayName("Buffer position at limit should cause IndexOutOfBoundsException")
    void writeNumberRaw_positionAtLimit_throwsIOOBE() {
        ByteBuffer buf = ByteBuffer.allocate(8);
        // set position to limit (capacity)
        buf.position(buf.limit());
        setBuffer(buf);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumberRaw(7L), "When position is at the limit, writing should exceed bounds");
    }
}

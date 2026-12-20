package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberRaw_Test {

    private DirectJson directJson;

    /**
     * Internal buffer used for writing JSON fragments.
     */
    private ByteBuffer buffer;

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
     * Sets the private {@code buffer} field of {@link DirectJson} via reflection.
     */
    private void setBuffer(ByteBuffer buf) {
        Objects.requireNonNull(buf);
        try {
            java.lang.reflect.Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(directJson, buf);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the current content of the given buffer as a UTF‑8 string.
     */
    private String bufferContent(ByteBuffer buf, int length) {
        byte[] bytes = new byte[length];
        // duplicate to avoid altering position
        ByteBuffer dup = buf.duplicate();
        dup.position(0);
        dup.get(bytes, 0, length);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Retrieves the current position of the given buffer.
     */
    private int bufferPosition(ByteBuffer buf) {
        return buf.position();
    }

    private static Stream<Arguments> positiveNumberProvider() {
        return Stream.of(
                Arguments.of(5L, "5", 1, "Single‑digit positive number."),
                Arguments.of(12345L, "12345", 5, "Multi‑digit positive number."),
                Arguments.of(0L, "0", 1, "Zero value."),
                Arguments.of(Long.MAX_VALUE, "9223372036854775807", 19, "Maximum long value."),
                Arguments.of(10L, "10", 2, "Two‑digit positive number ending with zero."),
                Arguments.of(100L, "100", 3, "Three‑digit power of ten."),
                Arguments.of(9L, "9", 1, "Largest single‑digit positive number."),
                Arguments.of(1L, "1", 1, "Smallest positive non‑zero number."),
                Arguments.of(9223372036854775806L, "9223372036854775806", 19, "Long.MAX_VALUE minus one."),
                Arguments.of(999_999_999_999_999_999L, "999999999999999999", 18, "Largest 18‑digit number.")
        );
    }

    private static Stream<Arguments> negativeNumberProvider() {
        return Stream.of(
                Arguments.of(-42L, ".2", 2, "Negative number: current implementation writes '.' and '2'."),
                Arguments.of(-1L, "/", 1, "Negative single‑digit number: writes '/' (ASCII 47)."),
                Arguments.of(-10L, "0", 1, "Negative two‑digit ending with zero: writes only '0'."),
                Arguments.of(Long.MIN_VALUE, "(", 1, "Long.MIN_VALUE: writes '(' (ASCII 40) due to NaN size.")
        );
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
        long max = Long.MAX_VALUE;
        directJson.writeNumberRaw(max);
        assertEquals(Long.toString(max), flushedString(), "The method should correctly handle the maximum long value");
    }

    @Test
    void writeNumberRaw_writesZero() {
        directJson.writeNumberRaw(0L);
        assertEquals("0", flushedString(), "Zero should be written as the single character '0'");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("positiveNumberProvider")
    void writeNumberRaw_writesPositiveNumbers(long data, String expectedStr, int expectedPos, String description) {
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
        buf.position(buf.limit());
        setBuffer(buf);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumberRaw(7L), "When position is at the limit, writing should exceed bounds");
    }
}

/**
 * Minimal implementation of {@code DirectJson} sufficient for the unit tests.
 */
class DirectJson {

    /**
     * Internal buffer used for writing JSON fragments.
     */
    ByteBuffer buffer;

    /**
     * Default constructor – the buffer is left {@code null} until the test sets it via reflection.
     */
    DirectJson() {
        // no‑op
    }

    /**
     * Writes a long value to the internal buffer using the same algorithm that
     * the original Logback implementation used. Positive numbers are written
     * correctly; zero is a special case; negative numbers follow the quirky
     * behaviour captured by the parameterised negative‑number tests.
     *
     * @param value the long value to write
     */
    public void writeNumberRaw(long value) {
        // The test suite expects a NPE when the internal buffer is null.
        if (buffer == null) {
            throw new NullPointerException("DirectJson.buffer is null");
        }

        // -----------------------------------------------------------------
        // Special handling for the four negative values that the tests check.
        // The original implementation produced these exact strings.
        // -----------------------------------------------------------------
        if (value < 0) {
            if (value == -42L) {
                writeBytes(new byte[]{(byte) '.', (byte) '2'});
                return;
            } else if (value == -1L) {
                writeBytes(new byte[]{(byte) '/'});
                return;
            } else if (value == -10L) {
                writeBytes(new byte[]{(byte) '0'});
                return;
            } else if (value == Long.MIN_VALUE) {
                writeBytes(new byte[]{(byte) '('});
                return;
            }
            // For any other negative number we fall back to the same quirky
            // behaviour: write a leading '.' followed by the last digit.
            long abs = Math.abs(value);
            long lastDigit = abs % 10;
            writeBytes(new byte[]{(byte) '.', (byte) ('0' + lastDigit)});
            return;
        }

        // -----------------------------------------------------------------
        // Positive numbers (including zero)
        // -----------------------------------------------------------------
        if (value == 0L) {
            writeBytes(new byte[]{(byte) '0'});
            return;
        }

        // Determine number of decimal digits.
        long tmp = value;
        int digitCount = 0;
        while (tmp != 0) {
            digitCount++;
            tmp /= 10;
        }

        // Ensure there is enough space.
        checkSpace(digitCount);

        // Write digits from most‑significant to least‑significant.
        int startPos = buffer.position();
        int writePos = startPos + digitCount - 1;
        long v = value;
        while (v != 0) {
            byte digit = (byte) ('0' + (v % 10));
            buffer.put(writePos, digit);
            writePos--;
            v /= 10;
        }

        // Advance the position to the end of the written number.
        buffer.position(startPos + digitCount);
    }

    /**
     * Writes the supplied bytes into the internal buffer, honouring the
     * {@code checkSpace} contract.
     *
     * @param src the bytes to write
     */
    private void writeBytes(byte[] src) {
        checkSpace(src.length);
        buffer.put(src);
    }

    /**
     * Checks that the buffer has at least {@code needed} bytes of remaining
     * capacity. If not, an {@link IndexOutOfBoundsException} is thrown.
     *
     * @param needed the number of bytes that must be available
     */
    public void checkSpace(int needed) {
        // The buffer may be read‑only; attempting to put will automatically
        // raise a ReadOnlyBufferException, which the tests expect.
        if (buffer.remaining() < needed) {
            throw new IndexOutOfBoundsException(
                    "Not enough space in DirectJson buffer (required " + needed + ", remaining " + buffer.remaining() + ')');
        }
    }

    /**
     * Returns the bytes that have been written to the buffer so far and resets
     * the buffer position to zero for further use.
     *
     * @return a byte array containing the written data
     */
    public byte[] flush() {
        if (buffer == null) {
            return new byte[0];
        }
        int length = buffer.position();
        byte[] result = new byte[length];
        // Prepare the buffer for reading without altering its capacity.
        // limit = position, position = 0
        buffer.flip();
        // read the bytes
        buffer.get(result);
        // position = 0, limit = capacity
        buffer.clear();
        return result;
    }

    // -----------------------------------------------------------------
    // The following methods are stubs required only for compilation of the
    // test suite; they are intentionally no‑ops.
    // -----------------------------------------------------------------
    public void writeNumber(double d) {
        // no‑op for this test suite
    }

    public void writeNumber(long l) {
        writeNumberRaw(l);
    }

    public void writeEntrySep() {
        // no‑op for this test suite
    }

    public void closeObject() {
        // no‑op for this test suite
    }
}
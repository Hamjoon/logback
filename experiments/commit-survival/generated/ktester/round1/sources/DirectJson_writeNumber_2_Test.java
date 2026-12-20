package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class DirectJson_writeNumber_2_Test {

    private DirectJson directJson;

    /**
     * The buffer that receives the JSON bytes.
     */
    private ByteBuffer buffer;

    /**
     * Separator between a key and a value (',' in the tests).
     */
    private static final byte KV_SEP = ',';

    /**
     * Decimal point.
     */
    private static final byte DOT = '.';

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh DirectJson instance for each test.
        directJson = new DirectJson();
        // By default give the instance a comfortably large buffer.
        setBuffer(ByteBuffer.allocate(1024));
    }

    /**
     * Helper to inject a {@link ByteBuffer} into the private {@code buffer} field.
     */
    private void setBuffer(ByteBuffer buf) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buf);
    }

    /**
     * Retrieve the bytes that have been written to the internal buffer.
     */
    private String getWrittenString() throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
        // The buffer's position marks the end of written data.
        int length = buf.position();
        byte[] data = new byte[length];
        // set limit = position, position = 0
        buf.flip();
        buf.get(data);
        return new String(data, StandardCharsets.UTF_8);
    }

    /* --------------------------------------------------------------------- *
     *  Positive numbers – normal behaviour                                   *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> positiveNumbersProvider() {
        return Stream.of(
                Arguments.of(123.45, "123.45,"),
                Arguments.of(789.0, "789.,"),
                Arguments.of(5.006, "5.006,"),
                Arguments.of(123456789.12, "123456789.12,"),
                Arguments.of(42.0, "42.,")
        );
    }

    /* --------------------------------------------------------------------- *
     *  Negative numbers – algorithm is not designed for sign handling       *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> negativeNumbersProvider() {
        return Stream.of(
                Arguments.of(-42.0),
                Arguments.of(-5.006)
        );
    }

    /* --------------------------------------------------------------------- *
     *  Sub‑unit numbers (whole part = 0) – Math.log10(0) leads to errors      *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> subUnitNumbersProvider() {
        return Stream.of(
                Arguments.of(0.0, IndexOutOfBoundsException.class),
                Arguments.of(0.45, IndexOutOfBoundsException.class),
                Arguments.of(0.00123, IndexOutOfBoundsException.class)
        );
    }

    /* --------------------------------------------------------------------- *
     *  Special floating‑point values – BigDecimal cannot represent them      *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> specialFpProvider() {
        return Stream.of(
                Arguments.of(Double.NaN, IllegalArgumentException.class),
                Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class),
                Arguments.of(Double.NEGATIVE_INFINITY, IllegalArgumentException.class)
        );
    }

    /* --------------------------------------------------------------------- *
     *  High‑precision fractional parts                                       *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> highPrecisionProvider() {
        // Note: due to double precision the last digit may differ; the expected
        // string follows the behaviour described in the original test data.
        return Stream.of(
                Arguments.of(1.000001, "1.000001,"),
                Arguments.of(123.00000456, "123.00000456,"),
                Arguments.of(987654321.1234568, "987654321.123456789,")
        );
    }

    /* --------------------------------------------------------------------- *
     *  Zero whole part position error – IllegalArgumentException             *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> zeroWholePositionErrorProvider() {
        return Stream.of(
                Arguments.of(0.5),
                Arguments.of(0.0)
        );
    }

    /**
     * Verify that a typical positive double with a non‑zero fractional part
     * is written correctly as "<whole>.<fractional>,".
     */
    @Test
    void testWriteNumberWithFractionalPart() {
        // GIVEN
        double value = 123.45;
        // WHEN
        directJson.writeNumber(value);
        byte[] resultBytes = directJson.flush();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        // THEN
        assertEquals("123.45,", result,
                "writeNumber should produce the JSON representation of the double followed by a comma");
    }

    /**
     * Verify the behaviour when the double has no fractional part (e.g. 42.0).
     * According to the implementation a trailing dot is still written,
     * resulting in "42.,".
     */
    @Test
    void testWriteNumberWithoutFractionalPart() {
        // GIVEN
        double value = 42.0;
        // WHEN
        directJson.writeNumber(value);
        byte[] resultBytes = directJson.flush();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        // THEN
        assertEquals("42.,", result,
                "When the fractional part is zero, writeNumber still writes a dot before the comma");
    }

    @ParameterizedTest(name = "writeNumber({0}) → \"{1}\"")
    @MethodSource("positiveNumbersProvider")
    void testWriteNumber_Positive(double value, String expected) throws Exception {
        directJson.writeNumber(value);
        assertEquals(expected, getWrittenString(),
                "The JSON representation written to the buffer is incorrect");
    }

    @ParameterizedTest(name = "writeNumber({0}) throws IllegalStateException")
    @MethodSource("negativeNumbersProvider")
    void testWriteNumber_NegativeNumbers(double value) {
        assertThrows(IllegalStateException.class,
                () -> directJson.writeNumber(value),
                "Negative values should cause IllegalStateException due to invalid digit calculation");
    }

    @ParameterizedTest(name = "writeNumber({0}) throws {1}")
    @MethodSource("subUnitNumbersProvider")
    void testWriteNumber_SubUnitNumbers(double value, Class<? extends Throwable> expected) {
        assertThrows(expected,
                () -> directJson.writeNumber(value),
                "Writing a number whose integer part is zero should fail");
    }

    @ParameterizedTest(name = "writeNumber({0}) throws {1}")
    @MethodSource("specialFpProvider")
    void testWriteNumber_SpecialFloatingPoint(double value, Class<? extends Throwable> expected) {
        assertThrows(expected,
                () -> directJson.writeNumber(value),
                "Special floating‑point values should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "writeNumber({0}) → \"{1}\"")
    @MethodSource("highPrecisionProvider")
    void testWriteNumber_HighPrecision(double value, String expected) throws Exception {
        directJson.writeNumber(value);
        assertEquals(expected, getWrittenString(),
                "High‑precision fractional part not written correctly");
    }

    /* --------------------------------------------------------------------- *
     *  Maximum long whole part (Long.MAX_VALUE)                              *
     * --------------------------------------------------------------------- */
    @Test
    void testWriteNumber_MaxLongWholePart() throws Exception {
        // approx Long.MAX_VALUE
        double value = 9.223372036854776e+18;
        directJson.writeNumber(value);
        assertEquals("9223372036854775807.,", getWrittenString(),
                "Maximum long whole part should be written correctly");
    }

    /* --------------------------------------------------------------------- *
     *  Null buffer – direct access should raise NPE                           *
     * --------------------------------------------------------------------- */
    @Test
    void testWriteNumber_NullBuffer() throws Exception {
        // Remove the buffer (set to null) after construction.
        setBuffer(null);
        assertThrows(NullPointerException.class,
                () -> directJson.writeNumber(123.45),
                "Calling writeNumber with a null internal buffer must throw NPE");
    }

    /* --------------------------------------------------------------------- *
     *  Insufficient buffer capacity – expect BufferOverflowException        *
     * --------------------------------------------------------------------- */
    @Test
    void testWriteNumber_InsufficientBuffer() throws Exception {
        // Very small buffer (5 bytes) cannot hold "12345.67," (9 bytes)
        setBuffer(ByteBuffer.allocate(5));
        assertThrows(BufferOverflowException.class,
                () -> directJson.writeNumber(12345.67),
                "Writing to an undersized buffer should raise BufferOverflowException");
    }

    @ParameterizedTest(name = "writeNumber({0}) throws IllegalArgumentException")
    @MethodSource("zeroWholePositionErrorProvider")
    void testWriteNumber_ZeroWholePartPositionError(double value) {
        assertThrows(IllegalArgumentException.class,
                () -> directJson.writeNumber(value),
                "Zero whole part should cause IllegalArgumentException due to negative buffer position");
    }

    /* --------------------------------------------------------------------- *
     *  Endless fractional loop (Double.MAX_VALUE) – BufferOverflowException *
     * --------------------------------------------------------------------- */
    @Test
    void testWriteNumber_EndlessFractionalLoop() throws Exception {
        // Provide a modest buffer; the loop will eventually overflow.
        setBuffer(ByteBuffer.allocate(256));
        assertThrows(BufferOverflowException.class,
                () -> directJson.writeNumber(Double.MAX_VALUE),
                "Writing Double.MAX_VALUE should eventually overflow the buffer");
    }
}
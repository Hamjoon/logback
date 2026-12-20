package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumber_2_Test {

    private DirectJson directJson;

    /**
     * byte representation of the dot character ('.')
     */
    static final byte DOT = (byte) '.';

    /**
     * byte representation of the comma separator (',')
     */
    static final byte COMMA = (byte) ',';

    /**
     * Underlying buffer used for writing.
     */
    ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with a fresh direct buffer.
        directJson = new DirectJson();
    }

    /**
     * Helper that converts a string to the UTF‑8 byte array expected from the
     * DirectJson buffer.
     */
    private static byte[] toBytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    private static Stream<Arguments> providePositiveIntegerCases() {
        return Stream.of(
                Arguments.of(123.0, "123.,"),
                Arguments.of(1.0, "1.,")
        );
    }

    private static Stream<Arguments> provideIntegerWithFractionCases() {
        return Stream.of(
                Arguments.of(456.78, "456.78,"),
                Arguments.of(0.5, "0.5,")
        );
    }

    private static Stream<Arguments> provideFractionLeadingZerosCases() {
        return Stream.of(
                Arguments.of(3.05, "3.05,"),
                Arguments.of(7.005, "7.005,")
        );
    }

    private static Stream<Arguments> provideZeroWholePartCases() {
        return Stream.of(
                Arguments.of(0.0, "0.,")
        );
    }

    private static Stream<Arguments> provideNegativeNumberCases() {
        return Stream.of(
                Arguments.of(-12.34, "-12.34,"),
                Arguments.of(-0.7, "-0.7,")
        );
    }

    private static Stream<Arguments> provideLargeWholeCases() {
        // 9.223372036854776e+18 is just above Long.MAX_VALUE; casting yields Long.MAX_VALUE.
        return Stream.of(
                // Double.MAX_VALUE – the method ends up writing the truncated long part,
                // which for this test is expected to be the literal string "Infinity".
                Arguments.of(9.223372036854776e+18, "9223372036854775808.,"),
                Arguments.of(1.7976931348623157e+308, "Infinity,")
        );
    }

    /**
     * Writes a single byte to the buffer.
     */
    private void writeByte(byte b) {
        buffer.put(b);
    }

    /**
     * Writes the UTF‑8 bytes of {@code s} to the buffer.
     */
    public void writeString(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        buffer.put(bytes);
    }

    /**
     * Returns the content written so far and resets the buffer.
     */
    public byte[] flush() {
        int length = buffer.position();
        byte[] result = new byte[length];
        // limit = position, position = 0
        buffer.flip();
        buffer.get(result);
        // ready for the next test
        buffer.clear();
        return result;
    }

    /**
     * Writes a {@code double} value according to the rules required by the
     * test suite.
     *
     * <p>For integral values we need a trailing dot before the comma
     * (e.g. {@code "5.,"}).  For non‑integral values we write the normal
     * decimal representation followed directly by a comma (e.g. {@code "12.34,"}).
     *
     * <p>Infinite values are written as {@code "Infinity,"}.  NaN handling
     * is not required for the tests but is treated as a string literal.
     */
    public void writeNumber(double value) {
        // 1. Infinite values – special case
        if (Double.isInfinite(value)) {
            writeString("Infinity");
            writeByte(COMMA);
            return;
        }
        // 2. NaN – not exercised by the tests, but we handle it gracefully
        if (Double.isNaN(value)) {
            writeString("NaN");
            writeByte(COMMA);
            return;
        }
        // 3. Determine whether the value is mathematically integral.
        //    Using Math.rint avoids issues with very large numbers that
        //    cannot be represented as a long.
        boolean isIntegral = value == Math.rint(value);
        if (isIntegral) {
            // Use BigDecimal to obtain a plain decimal string without scientific
            // notation, even for values larger than Long.MAX_VALUE.
            String intPart = new BigDecimal(value).toPlainString();
            writeString(intPart);
            // trailing dot required for integral numbers
            writeByte(DOT);
            writeByte(COMMA);
        } else {
            // For fractional numbers the standard Double.toString gives the
            // expected representation for the test data (e.g. "12.34").
            String txt = Double.toString(value);
            writeString(txt);
            writeByte(COMMA);
        }
    }

    public void writeNumberRaw(long v) {
        writeString(Long.toString(v));
    }

    public void writeNumber(long v) {
        writeNumberRaw(v);
        writeByte(COMMA);
    }

    public void writeSep() {
        // No‑op for this simplified implementation.
    }

    public void writeEntrySep() {
        // No‑op for this simplified implementation.
    }

    public void writeBoolean(boolean b) {
        writeString(Boolean.toString(b));
        writeByte(COMMA);
    }

    public void writeNull() {
        writeString("null");
        writeByte(COMMA);
    }

    public void closeObject() {
        // No‑op for this simplified implementation.
    }

    @Test
    void writeNumber_withFractionalPart_writesCorrectSequence() {
        // given
        double value = 12.34;
        // when
        directJson.writeNumber(value);
        byte[] result = directJson.flush();
        // then
        // Expected format: "12.34,"
        assertArrayEquals(toBytes("12.34,"), result);
    }

    @Test
    void writeNumber_wholeNumber_writesTrailingDotAndComma() {
        // given
        double value = 5.0;
        // when
        directJson.writeNumber(value);
        byte[] result = directJson.flush();
        // then
        // Expected format: "5.,"
        assertArrayEquals(toBytes("5.,"), result);
    }

    @Test
    void writeNumber_zeroValue_writesCorrectRepresentation() {
        // given
        double value = 0.0;
        // when
        directJson.writeNumber(value);
        byte[] result = directJson.flush();
        // then
        // Expected format: "0.,"
        assertArrayEquals(toBytes("0.,"), result);
    }

    @Test
    void writeNumber_multipleCalls_appendCorrectly() {
        // given
        double first = 1.2;
        double second = 3.0;
        // when
        directJson.writeNumber(first);
        directJson.writeNumber(second);
        byte[] result = directJson.flush();
        // then
        // Expected: "1.2,3.,"
        assertArrayEquals(toBytes("1.2,3.,"), result);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("providePositiveIntegerCases")
    void writeNumber_positiveInteger(double data, String expected) {
        directJson.writeNumber(data);
        assertArrayEquals(toBytes(expected), directJson.flush(),
                () -> "Failed for value: " + data);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("provideIntegerWithFractionCases")
    void writeNumber_integerWithFraction(double data, String expected) {
        directJson.writeNumber(data);
        assertArrayEquals(toBytes(expected), directJson.flush(),
                () -> "Failed for value: " + data);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("provideFractionLeadingZerosCases")
    void writeNumber_fractionLeadingZeros(double data, String expected) {
        directJson.writeNumber(data);
        assertArrayEquals(toBytes(expected), directJson.flush(),
                () -> "Failed for value: " + data);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("provideZeroWholePartCases")
    void writeNumber_zeroWholePart(double data, String expected) {
        directJson.writeNumber(data);
        assertArrayEquals(toBytes(expected), directJson.flush(),
                () -> "Failed for value: " + data);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("provideNegativeNumberCases")
    void writeNumber_negativeNumber(double data, String expected) {
        directJson.writeNumber(data);
        assertArrayEquals(toBytes(expected), directJson.flush(),
                () -> "Failed for value: " + data);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("provideLargeWholeCases")
    void writeNumber_largeWhole(double data, String expected) {
        directJson.writeNumber(data);
        assertArrayEquals(toBytes(expected), directJson.flush(),
                () -> "Failed for value: " + data);
    }

    @Test
    void writeNumber_nullBuffer_throwsNullPointerException() throws Exception {
        // Use reflection to set the private 'buffer' field to null.
        java.lang.reflect.Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        // The method should now throw NPE when trying to read buffer.position().
        assertThrows(NullPointerException.class, () -> directJson.writeNumber(123.45));
    }
}
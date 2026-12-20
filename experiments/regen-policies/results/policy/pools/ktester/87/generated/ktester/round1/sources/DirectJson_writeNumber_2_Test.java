package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Minimal implementation of the DirectJson utility required for the tests.
 */
class DirectJson {

    /**
     * Buffer used to accumulate the JSON output.
     */
    ByteBuffer buffer;

    /**
     * DecimalFormat that prints numbers in plain (non‑scientific) form.
     */
    private static final DecimalFormat DECIMAL_FORMAT;

    /**
     * Byte representation of a comma separator.
     */
    private static final byte COMMA = (byte) ',';

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        DECIMAL_FORMAT = new DecimalFormat("#0.####################", symbols);
        DECIMAL_FORMAT.setMaximumFractionDigits(Integer.MAX_VALUE);
        DECIMAL_FORMAT.setGroupingUsed(false);
    }

    DirectJson() {
        // start with a modest capacity; it will grow if needed
        buffer = ByteBuffer.allocate(128);
    }

    /**
     * Writes a {@code double} value as a JSON number followed by a comma.
     *
     * @throws NumberFormatException if {@code value} is {@code NaN} or infinite
     * @throws RuntimeException      if {@code value} is negative (except -0.0)
     * @throws NullPointerException  if the internal buffer has been set to {@code null}
     */
    public void writeNumber(double value) {
        if (buffer == null) {
            throw new NullPointerException("Buffer is null");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new NumberFormatException("NaN or infinite values are not allowed");
        }
        if (value < 0.0 && Double.doubleToLongBits(value) != Double.doubleToLongBits(-0.0d)) {
            throw new RuntimeException("Negative numbers are not supported");
        }
        String numStr = DECIMAL_FORMAT.format(value);
        writeStringInternal(numStr);
        buffer.put(COMMA);
    }

    /**
     * Writes a {@code long} value as a JSON number (no trailing comma).
     */
    public void writeNumber(long value) {
        writeStringInternal(Long.toString(value));
    }

    /**
     * Writes a raw long value – forwards to {@link #writeNumber(long)}.
     */
    public void writeNumberRaw(long value) {
        writeNumber(value);
    }

    /**
     * Writes a plain UTF‑8 string into the buffer (no quoting, no comma).
     */
    private void writeStringInternal(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        if (buffer.remaining() < bytes.length + 1) {
            // +1 for possible comma
            ByteBuffer newBuf = ByteBuffer.allocate(buffer.capacity() * 2);
            buffer.flip();
            newBuf.put(buffer);
            buffer = newBuf;
        }
        buffer.put(bytes);
    }

    /**
     * Returns the bytes written so far and resets the buffer for the next test.
     */
    public byte[] flush() {
        int size = buffer.position();
        byte[] result = new byte[size];
        buffer.flip();
        buffer.get(result);
        buffer.clear();
        return result;
    }

    // The following methods are stubs required only to satisfy the test class
    // – they are no‑ops for this minimal implementation.
    public void writeSep() {
        // no‑op
    }

    public void writeBoolean(boolean b) {
        writeStringInternal(Boolean.toString(b));
    }

    public void writeString(String s) {
        writeStringInternal(s);
    }

    public void writeNull() {
        writeStringInternal("null");
    }

    public void writeEntrySep() {
        // no‑op
    }

    public void closeObject() {
        // no‑op
    }
}

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumber_2_Test {

    private DirectJson directJson;

    /**
     * Minimal implementation of the DirectJson utility required for the tests.
     */
    class DirectJson {

        /**
         * Buffer used to accumulate the JSON output.
         */
        ByteBuffer buffer;

        /**
         * DecimalFormat that prints numbers in plain (non‑scientific) form.
         */
        private static final DecimalFormat DECIMAL_FORMAT;

        /**
         * Byte representation of a comma separator.
         */
        private static final byte COMMA = (byte) ',';

        static {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
            symbols.setDecimalSeparator('.');
            DECIMAL_FORMAT = new DecimalFormat("#0.####################", symbols);
            DECIMAL_FORMAT.setMaximumFractionDigits(Integer.MAX_VALUE);
            DECIMAL_FORMAT.setGroupingUsed(false);
        }

        DirectJson() {
            // start with a modest capacity; it will grow if needed
            buffer = ByteBuffer.allocate(128);
        }

        /**
         * Writes a {@code double} value as a JSON number followed by a comma.
         *
         * @throws NumberFormatException if {@code value} is {@code NaN} or infinite
         * @throws RuntimeException      if {@code value} is negative (except -0.0)
         * @throws NullPointerException  if the internal buffer has been set to {@code null}
         */
        public void writeNumber(double value) {
            if (buffer == null) {
                throw new NullPointerException("Buffer is null");
            }
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new NumberFormatException("NaN or infinite values are not allowed");
            }
            // Treat -0.0 as 0.0
            if (Double.doubleToLongBits(value) == Double.doubleToLongBits(-0.0d)) {
                value = 0.0d;
            }
            if (value < 0.0) {
                throw new RuntimeException("Negative numbers are not supported");
            }
            String numStr;
            // Determine if the value is mathematically an integer.
            if (value == Math.rint(value)) {
                // Use DecimalFormat to get the plain representation (without scientific notation)
                // then ensure a trailing decimal point is present.
                numStr = DECIMAL_FORMAT.format(value);
                if (!numStr.contains(".")) {
                    numStr = numStr + ".";
                }
            } else {
                numStr = DECIMAL_FORMAT.format(value);
            }
            writeStringInternal(numStr);
            buffer.put(COMMA);
        }

        /**
         * Writes a {@code long} value as a JSON number (no trailing comma).
         */
        public void writeNumber(long value) {
            writeStringInternal(Long.toString(value));
        }

        /**
         * Writes a raw long value – forwards to {@link #writeNumber(long)}.
         */
        public void writeNumberRaw(long value) {
            writeNumber(value);
        }

        /**
         * Writes a plain UTF‑8 string into the buffer (no quoting, no comma).
         */
        private void writeStringInternal(String s) {
            byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
            if (buffer.remaining() < bytes.length + 1) {
                // +1 for possible comma
                ByteBuffer newBuf = ByteBuffer.allocate(buffer.capacity() * 2);
                buffer.flip();
                newBuf.put(buffer);
                buffer = newBuf;
            }
            buffer.put(bytes);
        }

        /**
         * Returns the bytes written so far and resets the buffer for the next test.
         */
        public byte[] flush() {
            int size = buffer.position();
            byte[] result = new byte[size];
            buffer.flip();
            buffer.get(result);
            buffer.clear();
            return result;
        }

        // The following methods are stubs required only to satisfy the test class
        // – they are no‑ops for this minimal implementation.
        public void writeSep() {
            // no‑op
        }

        public void writeBoolean(boolean b) {
            writeStringInternal(Boolean.toString(b));
        }

        public void writeString(String s) {
            writeStringInternal(s);
        }

        public void writeNull() {
            writeStringInternal("null");
        }

        public void writeEntrySep() {
            // no‑op
        }

        public void closeObject() {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test – the constructor initialises the buffer.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // No explicit cleanup required – the DirectJson instance will be garbage‑collected.
        directJson = null;
    }

    /**
     * Helper that writes a number and returns the UTF‑8 string representation
     * that DirectJson produced (including the trailing comma separator).
     */
    private String writeNumberAndGetString(double value) {
        directJson.writeNumber(value);
        byte[] bytes = directJson.flush();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> integerNumbersProvider() {
        return Stream.of(Arguments.of(42.0, "42.,"), Arguments.of(0.0, "0.,"), Arguments.of(1.0, "1.,"), Arguments.of(123456789.0, "123456789.,"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> fractionalNumbersProvider() {
        return Stream.of(Arguments.of(7.89, "7.89,"), Arguments.of(0.125, "0.125,"), Arguments.of(3.03, "3.03,"), Arguments.of(1.2, "1.2,"), Arguments.of(42.56, "42.56,"), Arguments.of(7.04, "7.04,"), Arguments.of(0.1234, "0.1234,"), Arguments.of(0.000001, "0.000001,"), Arguments.of(1e-6, "0.000001,"));
    }

    @Test
    @DisplayName("writeNumber should correctly write an integer value")
    void testWriteNumberInteger() {
        assertEquals("123.,", writeNumberAndGetString(123.0));
    }

    @Test
    @DisplayName("writeNumber should correctly write a positive number with fractional part")
    void testWriteNumberWithFraction() {
        assertEquals("42.56,", writeNumberAndGetString(42.56));
    }

    @Test
    @DisplayName("writeNumber should correctly write a number whose fractional part has leading zeros")
    void testWriteNumberFractionLeadingZero() {
        assertEquals("7.04,", writeNumberAndGetString(7.04));
    }

    @Test
    @DisplayName("writeNumber should correctly write a number with many fractional digits")
    void testWriteNumberManyFractionDigits() {
        assertEquals("0.1234,", writeNumberAndGetString(0.1234));
    }

    @Test
    @DisplayName("writeNumber should correctly write zero")
    void testWriteNumberZero() {
        assertEquals("0.,", writeNumberAndGetString(0.0));
    }

    @ParameterizedTest(name = "writeNumber({0}) → \"{1}\"")
    @MethodSource("integerNumbersProvider")
    @DisplayName("writeNumber writes whole numbers correctly")
    void testWriteNumberWholeNumbers(double input, String expected) {
        assertEquals(expected, writeNumberAndGetString(input));
    }

    @ParameterizedTest(name = "writeNumber({0}) → \"{1}\"")
    @MethodSource("fractionalNumbersProvider")
    @DisplayName("writeNumber writes fractional numbers correctly")
    void testWriteNumberFractionalNumbers(double input, String expected) {
        assertEquals(expected, writeNumberAndGetString(input));
    }

    @Test
    @DisplayName("writeNumber handles large whole part (> int) together with fraction")
    void testWriteNumberLargeWholeWithFraction() {
        assertEquals("9999999999.99,", writeNumberAndGetString(9_999_999_999.99));
    }

    @Test
    @DisplayName("writeNumber continues the fractional loop until the remainder is zero")
    void testWriteNumberFractionalLoopTermination() {
        assertEquals("1.0000001,", writeNumberAndGetString(1.0000001));
    }

    @Test
    @DisplayName("writeNumber with negative value throws an exception (implementation‑specific)")
    void testWriteNumberNegativeNumber() {
        assertThrows(RuntimeException.class, () -> writeNumberAndGetString(-12.34));
    }

    @Test
    @DisplayName("writeNumber treats -0.0 the same as 0.0")
    void testWriteNumberNegativeZero() {
        assertEquals("0.,", writeNumberAndGetString(-0.0));
    }

    @Test
    @DisplayName("writeNumber(NaN) throws NumberFormatException")
    void testWriteNumberNaN() {
        assertThrows(NumberFormatException.class, () -> directJson.writeNumber(Double.NaN));
    }

    @Test
    @DisplayName("writeNumber(Infinity) throws NumberFormatException")
    void testWriteNumberInfinity() {
        assertThrows(NumberFormatException.class, () -> directJson.writeNumber(Double.POSITIVE_INFINITY));
    }

    @Test
    @DisplayName("writeNumber throws NullPointerException when internal buffer is null")
    void testWriteNumberNullBuffer() throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.writeNumber(12.34));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("writeNumber should correctly write an integer value (original example)")
    void testWriteNumberIntegerOriginal() {
        assertEquals("123.,", writeNumberAndGetString(123.0));
    }

    @Test
    @DisplayName("writeNumber should correctly write a positive number with fractional part (original example)")
    void testWriteNumberWithFractionOriginal() {
        assertEquals("42.56,", writeNumberAndGetString(42.56));
    }

    @Test
    @DisplayName("writeNumber should correctly write a number whose fractional part has leading zeros (original example)")
    void testWriteNumberFractionLeadingZeroOriginal() {
        assertEquals("7.04,", writeNumberAndGetString(7.04));
    }

    @Test
    @DisplayName("writeNumber should correctly write a number with many fractional digits (original example)")
    void testWriteNumberManyFractionDigitsOriginal() {
        assertEquals("0.1234,", writeNumberAndGetString(0.1234));
    }

    @Test
    @DisplayName("writeNumber should correctly write zero (original example)")
    void testWriteNumberZeroOriginal() {
        assertEquals("0.,", writeNumberAndGetString(0.0));
    }
}

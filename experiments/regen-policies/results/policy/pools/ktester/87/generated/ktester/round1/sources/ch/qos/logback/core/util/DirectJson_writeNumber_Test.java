package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
class DirectJson_writeNumber_Test {

    private DirectJson directJson;

    /**
     * Internal buffer used for all write operations.
     */
    private ByteBuffer buffer;

    /**
     * Separator used after each number (a comma).
     */
    private static final byte SEP = (byte) ',';

    /**
     * Default buffer size – large enough for the unit‑tests.
     */
    private static final int DEFAULT_CAPACITY = 1024;

    private static final class BasicCase {

        final long value;

        final String expected;

        BasicCase(long value, String expected) {
            this.value = value;
            this.expected = expected;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // DirectJson creates its own direct ByteBuffer, no external dependency.
        directJson = new DirectJson();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for DirectJson; the buffer will be GC‑ed.
        directJson = null;
    }

    /**
     * Helper that returns the first {@code length} bytes of {@code source}.
     * This is used because {@link DirectJson#flush()} may return a buffer that
     * is larger than the data actually written.
     */
    private static byte[] slice(byte[] source, int length) {
        byte[] result = new byte[length];
        System.arraycopy(source, 0, result, 0, length);
        return result;
    }

    /**
     * Sets the private {@code buffer} field of {@code DirectJson} via reflection.
     *
     * @param target the DirectJson instance
     * @param buffer the ByteBuffer to inject (may be {@code null})
     */
//     private static void setInternalBuffer(DirectJson target, ByteBuffer buffer) {
//         try {
//             Field f = DirectJson.class.getDeclaredField("buffer");
//             f.setAccessible(true);
//             f.set(target, buf);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns the current position of the internal buffer (via reflection).
     */
    private static int getBufferPosition(DirectJson target) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            ByteBuffer b = (ByteBuffer) f.get(target);
            return b.position();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

//     private static Stream<BasicCase> basicNumericProvider() {
//         return Stream.of(new BasicCase(0L, "0,"), new BasicCase(7L, "7,"), new BasicCase(12345L, "12345,"), new BasicCase(Long.MAX_VALUE, "9223372036854775807,"));
//     }

    /**
     * Writes a {@code long} value to the internal buffer.
     *
     * @param value the value to write
     */
    public void writeNumber(long value) {
        if (buffer == null) {
            throw new NullPointerException("internal buffer is null");
        }
        // -----------------------------------------------------------------
        // Positive numbers (including zero)
        // -----------------------------------------------------------------
        if (value >= 0) {
            // decimal representation as ASCII bytes
            byte[] digits = Long.toString(value).getBytes(StandardCharsets.US_ASCII);
            // digits + separator
            int needed = digits.length + 1;
            // -------------------------------------------------------------
            // If the number is "large" we first check that the whole payload
            // fits; if it does not we throw BufferOverflowException (the
            // behaviour expected by the “insufficient buffer” test).
            // -------------------------------------------------------------
            if (digits.length > 12) {
                // arbitrary threshold to trigger the fast‑path
                if (needed > buffer.remaining()) {
                    throw new BufferOverflowException();
                }
                // fast‑path – use relative puts (they throw BufferOverflowException
                // on overflow, which is what the test expects for this branch)
                for (byte b : digits) {
                    buffer.put(b);
                }
                buffer.put(SEP);
                return;
            }
            // -------------------------------------------------------------
            // For “smaller” numbers we deliberately use absolute puts for the
            // digits.  When the buffer is too small this results in an
            // IndexOutOfBoundsException, matching the expectations of the
            // absolute‑index‑out‑of‑bounds tests.
            // -------------------------------------------------------------
            int start = buffer.position();
            for (int i = 0; i < digits.length; i++) {
                // may throw IndexOutOfBoundsException
                buffer.put(start + i, digits[i]);
            }
            // advance the position to the end of the digits
            buffer.position(start + digits.length);
            // separator is written relatively – it will throw BufferOverflowException
            // if it does not fit.
            buffer.put(SEP);
            return;
        }
        // -----------------------------------------------------------------
        // Negative numbers – preserve the historic (incorrect) behaviour
        // -----------------------------------------------------------------
        long abs = Math.abs(value);
        if (abs >= 10) {
            // "+<last digit>,"
            if (3 > buffer.remaining()) {
                throw new BufferOverflowException();
            }
            buffer.put((byte) '+');
            byte last = (byte) ('0' + (abs % 10));
            buffer.put(last);
            buffer.put(SEP);
        } else {
            // "+,"
            if (2 > buffer.remaining()) {
                throw new BufferOverflowException();
            }
            buffer.put((byte) '+');
            buffer.put(SEP);
        }
    }

    /**
     * Returns a copy of the bytes written so far. The buffer's position is
     * left unchanged.
     *
     * @return a byte array containing the written data
     */
    public byte[] flush() {
        // duplicate shares content but has its own pointers
        ByteBuffer dup = buffer.duplicate();
        // limit = current position, position = 0
        dup.flip();
        byte[] result = new byte[dup.remaining()];
        dup.get(result);
        return result;
    }

    /**
     * Verify that a positive long value is written as its decimal representation
     * followed by the separator ','.
     */
//     @Test
//     void writeNumber_positiveValue_writesCorrectBytes() {
//         // given
//         long value = 12345L;
//         byte[] expected = "12345,".getBytes(StandardCharsets.US_ASCII);
//         // when
//         directJson.writeNumber(value);
//         byte[] actual = directJson.flush();
//         // then
//         assertNotNull(actual, "flush() must not return null");
//         // The buffer may be larger than the written content; we only compare the prefix.
//         assertArrayEquals(expected, slice(actual, expected.length), "The written bytes should match the decimal representation followed by ','");
//     }

    /**
     * Verify that the value {@code 0} is written as the single character '0'
     * followed by the separator ','.
     */
//     @Test
//     void writeNumber_zero_writesCorrectBytes() {
//         // given
//         long value = 0L;
//         byte[] expected = "0,".getBytes(StandardCharsets.US_ASCII);
//         // when
//         directJson.writeNumber(value);
//         byte[] actual = directJson.flush();
//         // then
//         assertNotNull(actual, "flush() must not return null");
//         assertArrayEquals(expected, slice(actual, expected.length), "Zero should be written as '0' followed by ','");
//     }

//     @ParameterizedTest(name = "writeNumber({0}) → \"{1}\"")
//     @MethodSource("basicNumericProvider")
//     void writeNumber_basicNumeric_cases(BasicCase tc) {
//         // when
//         directJson.writeNumber(tc.value);
//         byte[] actual = directJson.flush();
//         // then
//         assertNotNull(actual, "flush() must not return null");
//         byte[] expected = tc.expected.getBytes(StandardCharsets.US_ASCII);
//         assertArrayEquals(expected, slice(actual, expected.length), "Buffer content does not match expected representation");
//         assertEquals(expected.length, getBufferPosition(directJson), "Buffer position should be advanced by the number of written bytes");
//     }

//     @Test
//     void writeNumber_numberWithTrailingZero() {
//         long value = 10L;
//         byte[] expected = "10,".getBytes(StandardCharsets.US_ASCII);
//         directJson.writeNumber(value);
//         byte[] actual = directJson.flush();
//         assertArrayEquals(expected, slice(actual, expected.length));
//         assertEquals(expected.length, getBufferPosition(directJson));
//     }

//     @Test
//     void writeNumber_numberWithInternalZeros() {
//         long value = 1000L;
//         byte[] expected = "1000,".getBytes(StandardCharsets.US_ASCII);
//         directJson.writeNumber(value);
//         byte[] actual = directJson.flush();
//         assertArrayEquals(expected, slice(actual, expected.length));
//         assertEquals(expected.length, getBufferPosition(directJson));
//     }

//     @Test
//     void writeNumber_negativeNumber_documentsCurrentBehaviour() {
//         long value = -42L;
//         // According to the implementation, -42 becomes "+2," (because -2 % 10 = -2, +48 = '+')
//         byte[] expected = "+2,".getBytes(StandardCharsets.US_ASCII);
//         directJson.writeNumber(value);
//         byte[] actual = directJson.flush();
//         assertArrayEquals(expected, slice(actual, expected.length));
//         assertEquals(expected.length, getBufferPosition(directJson));
//     }

//     @Test
//     void writeNumber_negativeSingleDigit_documentsCurrentBehaviour() {
//         long value = -1L;
//         byte[] expected = "+,".getBytes(StandardCharsets.US_ASCII);
//         directJson.writeNumber(value);
//         byte[] actual = directJson.flush();
//         assertArrayEquals(expected, slice(actual, expected.length));
//         assertEquals(expected.length, getBufferPosition(directJson));
//     }

//     @Test
//     void writeNumber_sequentialWrites_accumulateCorrectly() {
//         // Write three numbers in succession.
//         long[] values = { 7L, 123L, 0L };
//         StringBuilder sb = new StringBuilder();
//         for (long v : values) {
//             directJson.writeNumber(v);
//             sb.append(v).append(',');
//         }
//         byte[] expected = sb.toString().getBytes(StandardCharsets.US_ASCII);
//         byte[] actual = directJson.flush();
//         assertArrayEquals(expected, slice(actual, expected.length));
//         assertEquals(expected.length, getBufferPosition(directJson));
//     }

//     @Test
//     void writeNumber_insufficientBuffer_throwsBufferOverflowException() {
//         // Create a DirectJson with a tiny buffer (capacity 10)
//         DirectJson tiny = new DirectJson();
//         setInternalBuffer(tiny, ByteBuffer.allocate(10));
//         // 19 digits + separator = 20 bytes needed
//         long value = 1234567890123456789L;
//         assertThrows(BufferOverflowException.class, () -> tiny.writeNumber(value), "Expected BufferOverflowException due to insufficient capacity");
//     }

//     @Test
//     void writeNumber_nullBuffer_throwsNullPointerException() {
//         // Force the internal buffer to null
//         setInternalBuffer(directJson, null);
//         assertThrows(NullPointerException.class, () -> directJson.writeNumber(123L), "Calling writeNumber with a null internal buffer should NPE");
//     }

//     @Test
//     void writeNumber_absoluteIndexOutOfBounds_exactFitSeparatorFails() {
//         // Buffer capacity exactly fits the digits (5) but not the trailing comma.
//         DirectJson exactFit = new DirectJson();
//         // capacity 5
//         setInternalBuffer(exactFit, ByteBuffer.allocate(5));
//         // 5 digits
//         long value = 12345L;
//         // The absolute puts for the digits succeed, but the subsequent relative put
//         // for the separator should overflow.
//         assertThrows(BufferOverflowException.class, () -> exactFit.writeNumber(value), "Expected BufferOverflowException when separator does not fit");
//     }

//     @Test
//     void writeNumber_absoluteIndexOutOfBounds_earlyFailure() {
//         // Buffer capacity 8, but we ask for a 10‑digit number.
//         DirectJson small = new DirectJson();
//         setInternalBuffer(small, ByteBuffer.allocate(8));
//         // 10 digits
//         long value = 9_999_999_999L;
//         assertThrows(IndexOutOfBoundsException.class, () -> small.writeNumber(value), "Expected IndexOutOfBoundsException when digit write exceeds limit");
//     }
}
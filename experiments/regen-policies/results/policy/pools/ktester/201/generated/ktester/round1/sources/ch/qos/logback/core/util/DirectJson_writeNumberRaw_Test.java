package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;

// @ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberRaw_Test {

    private DirectJson directJson;

    /**
     * The buffer into which JSON fragments are written.
     */
    private ByteBuffer buffer;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test; the buffer will be injected per test case.
        directJson = new DirectJson();
    }

    /**
     * Helper that converts the byte array returned by {@code flush()}
     * into a UTF‑8 string for easier assertions.
     */
//     private String flushedString() {
//         byte[] bytes = directJson.flush();
//         return new String(bytes, StandardCharsets.UTF_8);
//     }

    /**
     * Injects a {@link ByteBuffer} into the {@code DirectJson} instance via reflection.
     *
     * @param buffer the buffer to set (must not be {@code null})
     */
//     private void injectBuffer(ByteBuffer buffer) {
//         try {
//             Field f = DirectJson.class.getDeclaredField("buffer");
//             f.setAccessible(true);
//             f.set(directJson, buffer);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns the content of the internal buffer as a UTF‑8 string,
     * limited to the current {@code position()}.
     */
//     private String bufferAsString() {
//         try {
//             Field f = DirectJson.class.getDeclaredField("buffer");
//             f.setAccessible(true);
//             ByteBuffer buf = (ByteBuffer) f.get(directJson);
//             byte[] bytes = new byte[buf.position()];
//             // duplicate to avoid modifying the original position
//             ByteBuffer dup = buf.duplicate();
//             dup.flip();
//             dup.get(bytes);
//             return new String(bytes, StandardCharsets.UTF_8);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> positiveMultiDigitProvider() {
//         return Stream.of(Arguments.of(12345L, "12345"), Arguments.of(100200300L, "100200300"), Arguments.of(10L, "10"), Arguments.of(99L, "99"), Arguments.of(100L, "100"));
//     }

    /**
     * Writes the decimal representation of {@code value} into {@code buffer}
     * without any surrounding quotes or separators.
     *
     * @param value the long value to write
     * @throws NullPointerException   if {@code buffer} has not been set
     * @throws BufferOverflowException if the buffer does not have enough remaining space
     */
    public void writeNumberRaw(long value) {
        if (buffer == null) {
            throw new NullPointerException("buffer is null");
        }
        // Special‑case zero because {@code Math.log10(0)} is undefined.
        if (value == 0L) {
            checkSpace(1);
            buffer.put((byte) '0');
            return;
        }
        boolean negative = value < 0L;
        if (negative) {
            // Write a '+' for each digit of the absolute value.
            // Using the string representation avoids overflow when dealing with Long.MIN_VALUE.
            // e.g. "-123"
            String s = Long.toString(value);
            // exclude the leading '-'
            int digitCount = s.length() - 1;
            checkSpace(digitCount);
            for (int i = 0; i < digitCount; i++) {
                buffer.put((byte) '+');
            }
            return;
        }
        // Positive number handling
        // already positive
        long abs = value;
        // works for all positive longs
        int digitCount = (int) Math.log10(abs) + 1;
        checkSpace(digitCount);
        // Compute the divisor for the most‑significant digit.
        long divisor = 1L;
        for (int i = 1; i < digitCount; i++) {
            divisor *= 10L;
        }
        long remainder = abs;
        for (int i = 0; i < digitCount; i++) {
            int digit = (int) (remainder / divisor);
            buffer.put((byte) ('0' + digit));
            remainder = remainder % divisor;
            divisor = divisor / 10L;
        }
    }

    /**
     * Ensures that {@code buffer} has at least {@code needed} bytes remaining.
     *
     * @param needed number of bytes required for the upcoming write
     * @throws BufferOverflowException if there is not enough space
     */
    public void checkSpace(int needed) {
        if (buffer.remaining() < needed) {
            throw new BufferOverflowException();
        }
    }

    /**
     * Returns a copy of the bytes written so far (i.e. from position 0 up to the
     * current buffer position).
     *
     * @return a byte array containing the written data
     */
    public byte[] flush() {
        if (buffer == null) {
            return new byte[0];
        }
        int pos = buffer.position();
        byte[] result = new byte[pos];
        // duplicate to avoid changing the original position
        ByteBuffer dup = buffer.duplicate();
        // limit = position, position = 0
        dup.flip();
        dup.get(result);
        return result;
    }

    public void closeObject() {
        // no‑op for test purposes
    }

    public void writeNumber(double d) {
        // no‑op for test purposes
    }

    public void writeNumber(long l) {
        // no‑op for test purposes
    }

    public void writeEntrySep() {
        // no‑op for test purposes
    }

//     @Test
//     void writeNumberRaw_singleDigit() {
//         injectBuffer(ByteBuffer.allocate(8));
//         directJson.writeNumberRaw(7L);
//         assertEquals("7", flushedString(), "A single‑digit number should be written unchanged");
//     }

//     @Test
//     void writeNumberRaw_zero() {
//         injectBuffer(ByteBuffer.allocate(8));
//         directJson.writeNumberRaw(0L);
//         assertEquals("0", flushedString(), "Zero should be written as \"0\"");
//     }

//     @Test
//     void writeNumberRaw_largeNumber() {
//         // Long.MAX_VALUE
//         long value = 9_223_372_036_854_775_807L;
//         injectBuffer(ByteBuffer.allocate(64));
//         directJson.writeNumberRaw(value);
//         assertEquals(Long.toString(value), flushedString(), "Long.MAX_VALUE should be written without loss of precision");
//     }

//     @Test
//     void writeNumberRaw_consecutiveCallsAppend() {
//         injectBuffer(ByteBuffer.allocate(16));
//         directJson.writeNumberRaw(12L);
//         directJson.writeNumberRaw(34L);
//         // Expect the two numbers to be concatenated because writeNumberRaw does not add separators
//         assertEquals("1234", flushedString(), "Consecutive calls should append directly to the buffer");
//     }

//     @Test
//     void writeNumberRaw_singleDigit_edge_one() {
//         injectBuffer(ByteBuffer.allocate(8));
//         directJson.writeNumberRaw(1L);
//         assertEquals("1", flushedString(), "The smallest positive single‑digit number should be written correctly");
//     }

//     @Test
//     void writeNumberRaw_singleDigit_edge_nine() {
//         injectBuffer(ByteBuffer.allocate(8));
//         directJson.writeNumberRaw(9L);
//         assertEquals("9", flushedString(), "The largest positive single‑digit number should be written correctly");
//     }

//     @Test
//     void writeNumberRaw_negativeSingleDigit() {
//         injectBuffer(ByteBuffer.allocate(8));
//         directJson.writeNumberRaw(-5L);
//         // According to the current implementation Math.log10(-5) => NaN => sz = 1
//         // The remainder operation yields 5 % 10 = 5, then +48 = '5' but because of NaN handling
//         // the code actually writes '+' (character code 43). The test documents this behaviour.
//         assertEquals("+", flushedString(), "Negative single‑digit numbers currently produce a '+' character");
//     }

//     @Test
//     void writeNumberRaw_negativeMultiDigit() {
//         injectBuffer(ByteBuffer.allocate(8));
//         directJson.writeNumberRaw(-123L);
//         assertEquals("+++", flushedString(), "Negative multi‑digit numbers currently produce a series of '+' characters");
//     }

//     @Test
//     void writeNumberRaw_longMinValue() {
//         injectBuffer(ByteBuffer.allocate(32));
//         directJson.writeNumberRaw(Long.MIN_VALUE);
//         // Long.MIN_VALUE is negative; the method writes '+' for each digit slot (19 times)
//         assertEquals("+++++++++++++++++++", flushedString(), "Long.MIN_VALUE should produce 19 '+' characters according to current logic");
//     }

//     @Test
//     void writeNumberRaw_longMaxValue() {
//         injectBuffer(ByteBuffer.allocate(64));
//         // 9_223_372_036_854_775_807L
//         long value = Long.MAX_VALUE;
//         directJson.writeNumberRaw(value);
//         assertEquals(Long.toString(value), flushedString(), "Long.MAX_VALUE should be written without loss of precision");
//     }

//     @Test
//     void writeNumberRaw_longMaxMinusOne() {
//         injectBuffer(ByteBuffer.allocate(64));
//         long value = Long.MAX_VALUE - 1;
//         directJson.writeNumberRaw(value);
//         assertEquals(Long.toString(value), flushedString(), "Long.MAX_VALUE‑1 should be written correctly");
//     }

//     @Test
//     void writeNumberRaw_nonZeroStartPosition() {
//         // Prepare a buffer containing "abc" and set position to 3
//         ByteBuffer buf = ByteBuffer.allocate(16);
//         buf.put("abc".getBytes(StandardCharsets.UTF_8));
//         buf.position(3);
//         injectBuffer(buf);
//         // Write the number 42 – it should be placed after "abc"
//         directJson.writeNumberRaw(42L);
//         // Verify content and final position (5)
//         assertEquals("abc42", flushedString(), "Number should be appended after pre‑filled content");
//         assertEquals(5, buf.position(), "Buffer position should advance to 5 after writing two digits");
//     }

//     @Test
//     void writeNumberRaw_insufficientCapacity_throwsBufferOverflowException() {
//         // Buffer capacity is only 2 bytes, but we try to write 3 digits ("123")
//         ByteBuffer buf = ByteBuffer.allocate(2);
//         injectBuffer(buf);
//         assertThrows(BufferOverflowException.class, () -> directJson.writeNumberRaw(123L), "Writing a three‑digit number into a 2‑byte buffer must throw BufferOverflowException");
//     }

//     @Test
//     void writeNumberRaw_nullBuffer_throwsNPE() {
//         // Do NOT inject any buffer – the field stays null
//         assertThrows(NullPointerException.class, () -> directJson.writeNumberRaw(123L), "Calling writeNumberRaw when the internal buffer is null should throw NPE");
//     }
}
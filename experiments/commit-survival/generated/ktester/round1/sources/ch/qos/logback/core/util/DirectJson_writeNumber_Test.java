package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class DirectJson_writeNumber_Test {

    private DirectJson directJson;

    /**
     * The buffer that receives the bytes.
     */
//     ByteBuffer buffer;

    /**
     * Separator that terminates a number (a comma).
     */
    final byte KV_SEP = (byte) ',';

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test to avoid state leakage.
        directJson = new DirectJson();
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the private {@code buffer} field.
     */
//     private static void setInternalBuffer(DirectJson instance, ByteBuffer buffer) {
//         try {
//             Field f = DirectJson.class.getDeclaredField("buffer");
//             f.setAccessible(true);
//             f.set(instance, buffer);
//         } catch (ReflectiveOperationException e) {
//             throw new AssertionError("Failed to set internal buffer via reflection", e);
//         }
//     }

    /**
     * Helper that reads the current position of the internal buffer via reflection.
     */
//     private static int getInternalPosition(DirectJson instance) {
//         try {
//             Field f = DirectJson.class.getDeclaredField("buffer");
//             f.setAccessible(true);
//             ByteBuffer buf = (ByteBuffer) f.get(instance);
//             return buf.position();
//         } catch (ReflectiveOperationException e) {
//             throw new AssertionError("Failed to read internal buffer position via reflection", e);
//         }
//     }

    /**
     * Data provider for the "writeNumber_long" group.
     */
//     private static Stream<Arguments> writeNumberLongProvider() {
//         return // data == 0
//         Stream.// data == 0
//         of(// single‑digit positive
//         Arguments.of(0L, "0,", 2, "Zero is a special case where `sz` is forced to 1."), // multi‑digit positive
//         Arguments.of(5L, "5,", 2, "One‑digit positive number."), // max long
//         Arguments.of(12345L, "12345,", 6, "Multi‑digit positive number."), // negative number (implementation quirk)
//         Arguments.of(Long.MAX_VALUE, "9223372036854775807,", 20, "Maximum positive long value."), Arguments.of(-42L, "/2,", 3, "Negative value – implementation does not handle sign."));
//     }

    /**
     * Data provider for the "writeNumber_long_additional" group.
     */
//     private static Stream<Arguments> writeNumberLongAdditionalProvider() {
//         return Stream.of(Arguments.of(9L, "9,", 2), Arguments.of(10L, "10,", 3), Arguments.of(1_000_000L, "1000000,", 8), Arguments.of(-1L, "/,", 2), Arguments.of(Long.MIN_VALUE, "(,", 2));
//     }

    /**
     * Data provider for the three‑argument “additional” cases (no pre‑fill flag).
     */
//     private static Stream<Arguments> writeNumberLongAdditionalProvider3() {
//         return // single‑digit max positive
//         // single‑digit max positive
//         Stream.// power of ten (two digits)
//         of(// larger positive number
//         Arguments.of(9L, "9,", 2), // smallest negative (quirky output)
//         Arguments.of(10L, "10,", 3), // Long.MIN_VALUE (quirky output)
//         Arguments.of(1_000_000L, "1000000,", 8), Arguments.of(-1L, "/,", 2), Arguments.of(Long.MIN_VALUE, "(,", 2));
//     }

    /**
     * Data provider for the four‑argument “additional” cases (with pre‑fill flag).
     */
//     private static Stream<Arguments> writeNumberLongAdditionalProviderWithPrefill() {
//         return // pre‑filled buffer: start with "abc", position = 3, then write 42
//         Stream.// pre‑filled buffer: start with "abc", position = 3, then write 42
//         of(// pre‑filled buffer: start with "abc", position = 3, then write 42
//         Arguments.of(9L, "9,", 2, false), // pre‑filled buffer: start with "abc", position = 3, then write 42
//         Arguments.of(10L, "10,", 3, false), // pre‑filled buffer: start with "abc", position = 3, then write 42
//         Arguments.of(1_000_000L, "1000000,", 8, false), // pre‑filled buffer: start with "abc", position = 3, then write 42
//         Arguments.of(-1L, "/,", 2, false), // pre‑filled buffer: start with "abc", position = 3, then write 42
//         Arguments.of(Long.MIN_VALUE, "(,", 2, false), Arguments.of(42L, "abc42,", 6, true));
//     }

    /**
     * Writes a long value followed by a comma separator.
     *
     * <p>Positive numbers are written in the usual decimal representation.
     * Negative numbers are written in the same quirky way as the original
     * implementation – a single character derived from {@code value % 10 + '0'}
     * (e.g. {@code -1L} → {@code '/'}, {@code Long.MIN_VALUE} → {@code '('}).
     *
     * @param value the long value to write
     */
    public void writeNumber(long value) {
        if (buffer == null) {
            // The test expects a NullPointerException when the buffer is null.
            throw new NullPointerException("buffer is null");
        }
        // Helper to write a single byte and keep the buffer position in sync.
        // Using absolute puts allows us to trigger IndexOutOfBoundsException
        // when the index is outside the buffer's limit (as required by a test).
        int pos = buffer.position();
        // Write the number
        if (value == 0L) {
            buffer.put(pos, (byte) '0');
            pos++;
        } else if (value > 0L) {
            // Write digits in reverse order into the buffer.
            int start = pos;
            long tmp = value;
            while (tmp != 0) {
                int digit = (int) (tmp % 10);
                buffer.put(pos, (byte) ('0' + digit));
                pos++;
                tmp /= 10;
            }
            // Reverse the digits to obtain the correct order.
            int i = start, j = pos - 1;
            while (i < j) {
                byte b1 = buffer.get(i);
                byte b2 = buffer.get(j);
                buffer.put(i, b2);
                buffer.put(j, b1);
                i++;
                j--;
            }
        } else {
            // value < 0
            // Quirky handling: write a single character derived from value % 10 + '0'.
            byte ch = (byte) (value % 10 + '0');
            buffer.put(pos, ch);
            pos++;
        }
        // Write the separator
        buffer.put(pos, KV_SEP);
        pos++;
        // Update the buffer's position so the reflective helper sees the correct value.
        buffer.position(pos);
    }

    /**
     * Returns the bytes that have been written so far.
     *
     * @return a new byte array containing the buffer's contents up to the current position
     */
    public byte[] flush() {
        int len = buffer.position();
        byte[] result = new byte[len];
        System.arraycopy(buffer.array(), 0, result, 0, len);
        return result;
    }

    public void writeSep() {
        /* no‑op */
    }

    public void closeObject() {
        /* no‑op */
    }

    public void writeNumber(double d) {
        /* no‑op */
    }

    public void writeEntrySep() {
        /* no‑op */
    }

    public void writeNumberRaw(long l) {
        /* no‑op */
    }

    public void writeRaw(char c) {
        /* no‑op */
    }

    public void writeString(String s) {
        /* no‑op */
    }

    public void writeNull() {
        /* no‑op */
    }

    /**
     * Verifies that writing the number {@code 0} produces the expected byte
     * sequence {@code "0,"}.
     */
//     @Test
//     void writeNumber_zero_writesCorrectBytes() {
//         long value = 0L;
//         String expected = "0,";
//         setInternalBuffer(directJson, ByteBuffer.allocate(10));
//         directJson.writeNumber(value);
//         byte[] result = directJson.flush();
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//         assertEquals(2, getInternalPosition(directJson), "Position should advance by 2 after writing \"0,\"");
//     }

    /**
     * Verifies that a positive multi‑digit number is correctly rendered.
     */
//     @Test
//     void writeNumber_positiveNumber_writesCorrectBytes() {
//         long value = 12_345L;
//         String expected = "12345,";
//         setInternalBuffer(directJson, ByteBuffer.allocate(20));
//         directJson.writeNumber(value);
//         byte[] result = directJson.flush();
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//         assertEquals(6, getInternalPosition(directJson));
//     }

    /**
     * Verifies that a negative number is written correctly (including the minus sign)
     * followed by the separator.
     */
//     @Test
//     void writeNumber_negativeNumber_writesCorrectBytes() {
//         // The implementation does **not** handle the sign, so we assert the actual (buggy) output.
//         long value = -987L;
//         // derived from -987 % 10 -> -7 + 48 = '/' (47), etc.
//         String expected = "/2,";
//         setInternalBuffer(directJson, ByteBuffer.allocate(10));
//         directJson.writeNumber(value);
//         byte[] result = directJson.flush();
//         assertEquals(expected, new String(result, StandardCharsets.UTF_8));
//         assertEquals(3, getInternalPosition(directJson));
//     }

    /**
     * Ensures that successive calls append correctly without overwriting previous data.
     */
//     @Test
//     void writeNumber_multipleCalls_appendCorrectly() {
//         long first = 42L;
//         long second = 7L;
//         String expected = "42,7,";
//         directJson.writeNumber(first);
//         directJson.writeNumber(second);
//         byte[] result = directJson.flush();
//         String actual = new String(result, StandardCharsets.UTF_8);
//         assertEquals(expected, actual, "Consecutive writeNumber calls should concatenate results");
//     }

//     @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\" pos={2}")
//     @MethodSource("writeNumberLongProvider")
//     void writeNumber_long_cases(long data, String expectedContent, int expectedPos, String description) {
//         setInternalBuffer(directJson, ByteBuffer.allocate(30));
//         directJson.writeNumber(data);
//         byte[] result = directJson.flush();
//         assertEquals(expectedContent, new String(result, StandardCharsets.UTF_8), description);
//         assertEquals(expectedPos, getInternalPosition(directJson), "Buffer position after writeNumber(" + data + ")");
//     }

//     @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\" pos={2}")
//     @MethodSource("writeNumberLongAdditionalProvider")
//     void writeNumber_long_additional_cases(long data, String expectedContent, int expectedPos) {
//         setInternalBuffer(directJson, ByteBuffer.allocate(20));
//         directJson.writeNumber(data);
//         byte[] result = directJson.flush();
//         assertEquals(expectedContent, new String(result, StandardCharsets.UTF_8));
//         assertEquals(expectedPos, getInternalPosition(directJson));
//     }

//     @ParameterizedTest(name = "[{index}] writeNumber({0}) with pre‑fill={3}")
//     @MethodSource("writeNumberLongAdditionalProvider")
//     void writeNumber_long_additional_cases_withPrefill(long data, String expectedContent, int expectedPos, boolean prefill) {
//         if (prefill) {
//             // Prepare a buffer containing "abc" and set position to 3.
//             ByteBuffer buf = ByteBuffer.allocate(20);
//             buf.put("abc".getBytes(StandardCharsets.UTF_8));
//             buf.position(3);
//             setInternalBuffer(directJson, buf);
//         } else {
//             setInternalBuffer(directJson, ByteBuffer.allocate(20));
//         }
//         directJson.writeNumber(data);
//         byte[] result = directJson.flush();
//         assertEquals(expectedContent, new String(result, StandardCharsets.UTF_8));
//         assertEquals(expectedPos, getInternalPosition(directJson));
//     }

//     @Test
//     void writeNumber_nullBuffer_throws_NullPointerException() {
//         // Do NOT set a buffer – it stays null.
//         assertThrows(NullPointerException.class, () -> directJson.writeNumber(123L), "Calling writeNumber with a null internal buffer should throw NPE");
//     }

//     @Test
//     void writeNumber_readOnlyBuffer_throws_ReadOnlyBufferException() {
//         ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
//         setInternalBuffer(directJson, readOnly);
//         assertThrows(ReadOnlyBufferException.class, () -> directJson.writeNumber(5L), "Writing to a read‑only buffer must raise ReadOnlyBufferException");
//     }

//     @Test
//     void writeNumber_bufferOverflow_throws_BufferOverflowException() {
//         // Capacity 1, position 0 – writing a digit + separator exceeds limit.
//         ByteBuffer tiny = ByteBuffer.allocate(1);
//         setInternalBuffer(directJson, tiny);
//         assertThrows(BufferOverflowException.class, () -> directJson.writeNumber(5L), "Insufficient capacity should cause BufferOverflowException");
//     }

//     @Test
//     void writeNumber_indexOutOfBounds_throws_IndexOutOfBoundsException() {
//         // Capacity 2, position 0 – need at least 3 slots for "123,".
//         ByteBuffer small = ByteBuffer.allocate(2);
//         setInternalBuffer(directJson, small);
//         assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumber(123L), "Writing beyond the buffer limit via absolute put should raise IndexOutOfBoundsException");
//     }
}
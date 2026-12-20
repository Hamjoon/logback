package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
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
     * Direct access to the private {@code buffer} field via reflection.
     */
    private Field bufferField;

    /**
     * Default initial capacity – large enough for the test cases.
     */
    private static final int DEFAULT_CAPACITY = 64;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        directJson = new DirectJson();
        // Obtain the private field once so we can reuse it.
        bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
    }

    /**
     * Helper that converts the bytes produced by {@link DirectJson#flush()}
     * into a UTF‑8 string.
     */
    private String flushedContent() {
        byte[] bytes = directJson.flush();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Injects a {@link ByteBuffer} with the given capacity into the {@code DirectJson}
     * instance. The buffer is a heap buffer so we can later read its backing array.
     */
    private void injectBuffer(int capacity) throws IllegalAccessException {
        ByteBuffer buf = ByteBuffer.allocate(capacity);
        bufferField.set(directJson, buf);
    }

    /**
     * Returns a hex string (lower‑case) representing the bytes that have been written
     * into the buffer up to its current {@code position()}.
     */
    private String bufferHexContent() throws IllegalAccessException {
        ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
        int pos = buf.position();
        byte[] bytes = new byte[pos];
        // Duplicate to avoid modifying the original position.
        ByteBuffer dup = buf.duplicate();
        dup.position(0);
        dup.get(bytes);
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Returns the current {@code position()} of the internal buffer.
     */
    private int bufferPosition() throws IllegalAccessException {
        ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
        return buf.position();
    }

    private static Stream<Arguments> positiveNumbersProvider() {
        return Stream.of(
                Arguments.of(1L, "31", 1),
                Arguments.of(12345L, "3132333435", 5),
                Arguments.of(9223372036854775807L, "39323233333732303336383534373735383037", 19)
        );
    }

    private static Stream<Arguments> negativeNumbersProvider() {
        return Stream.of(
                Arguments.of(-1L, "2f", 1),
                Arguments.of(-123L, "2d2c2b", 3)
        );
    }

    private static Stream<Arguments> powersOfTenProvider() {
        return Stream.of(
                Arguments.of(10L, "3130", 2),
                Arguments.of(99L, "3939", 2),
                Arguments.of(100L, "313030", 3),
                Arguments.of(999_999_999_999_999_999L, "3939393939393939393939393939393939", 18)
        );
    }

    private static Stream<Arguments> insufficientBufferProvider() {
        return Stream.of(
                Arguments.of(12345L, 4),
                Arguments.of(9223372036854775807L, 10)
        );
    }

    @Test
    @DisplayName("writeNumberRaw writes a single‑digit number correctly")
    void testSingleDigit() throws Exception {
        injectBuffer(8);
        directJson.writeNumberRaw(7L);
        assertEquals("37", bufferHexContent(), "ASCII for '7' is 0x37");
        assertEquals(1, bufferPosition());
    }

    @Test
    @DisplayName("writeNumberRaw writes a multi‑digit number correctly")
    void testMultiDigit() throws Exception {
        injectBuffer(32);
        directJson.writeNumberRaw(123456789L);
        assertEquals("313233343536373839", bufferHexContent(), "ASCII sequence for 123456789");
        assertEquals(9, bufferPosition());
    }

    @Test
    @DisplayName("writeNumberRaw writes zero correctly")
    void testZero() {
        directJson.writeNumberRaw(0L);
        assertEquals("0", flushedContent(), "The buffer should contain the ASCII representation of zero");
    }

    @Test
    @DisplayName("writeNumberRaw writes the maximum long value correctly")
    void testMaxLong() throws Exception {
        injectBuffer(64);
        directJson.writeNumberRaw(Long.MAX_VALUE);
        assertEquals(Long.toHexString(Long.MAX_VALUE), bufferHexContent(),
                "Buffer should contain ASCII digits of Long.MAX_VALUE");
        assertEquals(19, bufferPosition());
    }

    @Test
    @DisplayName("writeNumberRaw writes a number after previous writes")
    void testSequentialWrites() {
        directJson.writeNumberRaw(12L);
        directJson.writeNumberRaw(34L);
        // Expected concatenation of the two numbers because writeNumberRaw does not insert separators.
        assertEquals("1234", flushedContent(),
                "Sequential calls should append their textual representations");
    }

    @ParameterizedTest(name = "[{index}] writeNumberRaw({0})")
    @MethodSource("positiveNumbersProvider")
    @DisplayName("writeNumberRaw writes positive numbers correctly")
    void testPositiveNumbers(long data, String expectedHex, int expectedPos) throws Exception {
        injectBuffer(64);
        directJson.writeNumberRaw(data);
        assertEquals(expectedHex, bufferHexContent(),
                "Buffer content should match the ASCII representation of the number");
        assertEquals(expectedPos, bufferPosition(),
                "Buffer position should advance by the number of digits");
    }

    @Test
    @DisplayName("writeNumberRaw throws IllegalArgumentException for zero")
    void testZeroThrows() throws Exception {
        injectBuffer(8);
        assertThrows(IllegalArgumentException.class,
                () -> directJson.writeNumberRaw(0L),
                "Zero should cause IllegalArgumentException due to negative size calculation");
    }

    @ParameterizedTest(name = "[{index}] writeNumberRaw({0}) negative")
    @MethodSource("negativeNumbersProvider")
    @DisplayName("writeNumberRaw writes negative numbers (implementation quirk)")
    void testNegativeNumbers(long data, String expectedHex, int expectedPos) throws Exception {
        injectBuffer(16);
        directJson.writeNumberRaw(data);
        assertEquals(expectedHex, bufferHexContent(),
                "Negative numbers are written using the raw remainder logic");
        assertEquals(expectedPos, bufferPosition(),
                "Position should equal the absolute number of digits");
    }

    @Test
    @DisplayName("writeNumberRaw throws IllegalArgumentException for Long.MIN_VALUE")
    void testLongMinThrows() throws Exception {
        injectBuffer(32);
        assertThrows(IllegalArgumentException.class,
                () -> directJson.writeNumberRaw(Long.MIN_VALUE),
                "Long.MIN_VALUE should cause IllegalArgumentException due to invalid size");
    }

    @ParameterizedTest(name = "[{index}] writeNumberRaw({0})")
    @MethodSource("powersOfTenProvider")
    @DisplayName("writeNumberRaw correctly handles powers‑of‑ten boundaries")
    void testPowersOfTen(long data, String expectedHex, int expectedPos) throws Exception {
        injectBuffer(64);
        directJson.writeNumberRaw(data);
        assertEquals(expectedHex, bufferHexContent(),
                "Hex content should match the ASCII digits of the number");
        assertEquals(expectedPos, bufferPosition(),
                "Position should reflect the digit count");
    }

    @Test
    @DisplayName("writeNumberRaw writes after pre‑populated bytes")
    void testNonZeroStartPosition() throws Exception {
        // Buffer with 8 bytes capacity, pre‑populate first 4 bytes with 0x7b..0x7e
        ByteBuffer buf = ByteBuffer.allocate(16);
        buf.put((byte) 0x7b);
        buf.put((byte) 0x7c);
        buf.put((byte) 0x7d);
        buf.put((byte) 0x7e);
        // set position after the 4 pre‑populated bytes
        buf.position(4);
        bufferField.set(directJson, buf);
        directJson.writeNumberRaw(4567L);
        // Expected: initial 4 arbitrary bytes + ASCII '4','5','6','7'
        String expectedHex = "7b7c7d7e" + "34353637";
        assertEquals(expectedHex, bufferHexContent(),
                "Buffer should contain the initial bytes followed by the new digits");
        assertEquals(8, bufferPosition(),
                "Final position should be initial (4) + number of digits (4)");
    }

    @ParameterizedTest(name = "[{index}] writeNumberRaw({0}) with limit {1}")
    @MethodSource("insufficientBufferProvider")
    @DisplayName("writeNumberRaw throws IndexOutOfBoundsException when buffer too small")
    void testInsufficientBuffer(long data, int bufferLimit) throws Exception {
        // Allocate a buffer with the exact (insufficient) limit.
        ByteBuffer buf = ByteBuffer.allocate(bufferLimit);
        bufferField.set(directJson, buf);
        assertThrows(IndexOutOfBoundsException.class,
                () -> directJson.writeNumberRaw(data),
                "Writing beyond the buffer limit should raise IndexOutOfBoundsException");
    }
}
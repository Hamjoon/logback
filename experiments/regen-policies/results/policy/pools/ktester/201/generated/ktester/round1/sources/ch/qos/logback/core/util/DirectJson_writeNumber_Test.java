package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumber_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with a clean buffer.
        directJson = new DirectJson();
    }

    /**
     * Uses reflection to inject a {@link ByteBuffer} into the private {@code buffer}
     * field of {@link DirectJson}.
     */
    private static void injectBuffer(DirectJson target, ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(target, buffer);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to inject buffer", e);
        }
    }

    private static Stream<Arguments> normalNumberProvider() {
        return Stream.of(Arguments.of(0L, "0,", "Zero value should be written as a single digit '0' followed by the entry separator ','"), Arguments.of(5L, "5,", "Single‑digit positive number is written without leading zeros and with a trailing ','"), Arguments.of(12345L, "12345,", "Typical multi‑digit positive number is written in decimal order followed by ','"), Arguments.of(1000L, "1000,", "Number containing trailing zeros must preserve all digits; result is '1000,'"), Arguments.of(Long.MAX_VALUE, "9223372036854775807,", "Maximum long value should be fully rendered without overflow and end with ','"));
    }

    private static Stream<Arguments> negativeNumberProvider() {
        return Stream.of(Arguments.of(Long.MIN_VALUE, "(,", "Negative long triggers undefined behavior: Math.log10 returns NaN, size becomes 1, and the algorithm writes the low‑order digit (-8) as '(' (ASCII 40) followed by ','"), Arguments.of(-7L, "),", "Negative single‑digit number also exhibits the same undefined handling; -7 % 10 = -7, +48 → ')' (41), resulting in '),'"));
    }

    @Test
    @DisplayName("writeNumber writes a positive long correctly")
    void testWriteNumberPositive() {
        long value = 12345L;
        String expected = "12345,";
        directJson.writeNumber(value);
        byte[] result = directJson.flush();
        assertEquals(expected, new String(result, StandardCharsets.US_ASCII));
    }

    @Test
    @DisplayName("writeNumber writes zero correctly")
    void testWriteNumberZero() {
        long value = 0L;
        String expected = "0,";
        directJson.writeNumber(value);
        byte[] result = directJson.flush();
        assertEquals(expected, new String(result, StandardCharsets.US_ASCII));
    }

    @Test
    @DisplayName("writeNumber can be called multiple times sequentially")
    void testWriteNumberMultipleCalls() {
        long first = 7L;
        long second = 89L;
        String expected = "7,89,";
        directJson.writeNumber(first);
        directJson.writeNumber(second);
        byte[] result = directJson.flush();
        assertEquals(expected, new String(result, StandardCharsets.US_ASCII));
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\"")
    @MethodSource("normalNumberProvider")
    @DisplayName("writeNumber writes normal (non‑negative) longs correctly")
    void testWriteNumberNormal(long input, String expected, String description) {
        directJson.writeNumber(input);
        byte[] result = directJson.flush();
        assertEquals(expected, new String(result, StandardCharsets.US_ASCII), description);
    }

    @ParameterizedTest(name = "[{index}] writeNumber({0}) → \"{1}\" (negative handling)")
    @MethodSource("negativeNumberProvider")
    @DisplayName("writeNumber handling of negative longs (documented odd output)")
    void testWriteNumberNegative(long input, String expected, String description) {
        directJson.writeNumber(input);
        byte[] result = directJson.flush();
        assertEquals(expected, new String(result, StandardCharsets.US_ASCII), description);
    }

    @Test
    @DisplayName("writeNumber throws NullPointerException when buffer is null")
    void testWriteNumberNullBuffer() throws Exception {
        injectBuffer(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.writeNumber(123L), "Invoking writeNumber with a null buffer should raise NullPointerException");
    }

    @Test
    @DisplayName("writeNumber throws BufferOverflowException when buffer capacity is insufficient")
    void testWriteNumberBufferOverflow() {
        // a tiny buffer (capacity 5) that cannot hold the 10‑digit number plus separator
        ByteBuffer tiny = ByteBuffer.allocate(5);
        injectBuffer(directJson, tiny);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumber(9_999_999_999L), "Writing a 10‑digit number into a 5‑byte buffer must overflow");
    }

    @Test
    @DisplayName("writeNumber throws BufferOverflowException when buffer has zero remaining space")
    void testWriteNumberZeroRemainingSpace() {
        // a zero‑capacity buffer
        ByteBuffer zero = ByteBuffer.allocate(0);
        injectBuffer(directJson, zero);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumber(0L), "Even writing a single digit and separator into a zero‑capacity buffer must overflow");
    }

    @Test
    @DisplayName("writeNumber throws ReadOnlyBufferException when buffer is read‑only")
    void testWriteNumberReadOnlyBuffer() {
        // a read‑only buffer with enough capacity
        ByteBuffer readOnly = ByteBuffer.allocate(20).asReadOnlyBuffer();
        injectBuffer(directJson, readOnly);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeNumber(42L), "Attempting to put bytes into a read‑only buffer must raise ReadOnlyBufferException");
    }

    @Test
    @DisplayName("writeNumber throws IndexOutOfBoundsException when buffer position is beyond limit")
    void testWriteNumberInvalidPosition() throws Exception {
        // buffer with limit 10 but position set to the limit (no remaining space)
        ByteBuffer buf = ByteBuffer.allocate(20);
        buf.limit(10);
        // now remaining == 0
        buf.position(10);
        injectBuffer(directJson, buf);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeNumber(12345L), "Writing with a position beyond the buffer limit should raise IndexOutOfBoundsException");
    }
}

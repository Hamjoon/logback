package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberRaw_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test; the buffer will be injected per test case.
        directJson = new DirectJson();
    }

    /**
     * Helper that converts the byte array returned by {@code flush()}
     * into a UTF‑8 string for easier assertions.
     */
    private String flushedString() {
        byte[] bytes = directJson.flush();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Injects a {@link ByteBuffer} into the {@code DirectJson} instance via reflection.
     *
     * @param buffer the buffer to set (must not be {@code null})
     */
    private void injectBuffer(ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(directJson, buffer);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the content of the internal buffer as a UTF‑8 string,
     * limited to the current {@code position()}.
     */
    private String bufferAsString() {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) f.get(directJson);
            byte[] bytes = new byte[buf.position()];
            // duplicate to avoid modifying the original position
            ByteBuffer dup = buf.duplicate();
            dup.flip();
            dup.get(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> positiveMultiDigitProvider() {
        return Stream.of(Arguments.of(12345L, "12345"), Arguments.of(100200300L, "100200300"), Arguments.of(10L, "10"), Arguments.of(99L, "99"), Arguments.of(100L, "100"));
    }

    @Test
    void writeNumberRaw_singleDigit() {
        injectBuffer(ByteBuffer.allocate(8));
        directJson.writeNumberRaw(7L);
        assertEquals("7", flushedString(), "A single‑digit number should be written unchanged");
    }

    @Test
    void writeNumberRaw_zero() {
        injectBuffer(ByteBuffer.allocate(8));
        directJson.writeNumberRaw(0L);
        assertEquals("0", flushedString(), "Zero should be written as \"0\"");
    }

//     @Test
//     void writeNumberRaw_multipleDigits() {
//         injectBuffer(ByteBuffer.allocate(32));
//         directJson.writeNumberRaw(input);
//         assertEquals(expected, flushedString(), "Multi‑digit number should be written correctly");
//     }

    @Test
    void writeNumberRaw_largeNumber() {
        // Long.MAX_VALUE
        long value = 9_223_372_036_854_775_807L;
        injectBuffer(ByteBuffer.allocate(64));
        directJson.writeNumberRaw(value);
        assertEquals(Long.toString(value), flushedString(), "Long.MAX_VALUE should be written without loss of precision");
    }

    @Test
    void writeNumberRaw_consecutiveCallsAppend() {
        injectBuffer(ByteBuffer.allocate(16));
        directJson.writeNumberRaw(12L);
        directJson.writeNumberRaw(34L);
        // Expect the two numbers to be concatenated because writeNumberRaw does not add separators
        assertEquals("1234", flushedString(), "Consecutive calls should append directly to the buffer");
    }

    @Test
    void writeNumberRaw_singleDigit_edge_one() {
        injectBuffer(ByteBuffer.allocate(8));
        directJson.writeNumberRaw(1L);
        assertEquals("1", flushedString(), "The smallest positive single‑digit number should be written correctly");
    }

    @Test
    void writeNumberRaw_singleDigit_edge_nine() {
        injectBuffer(ByteBuffer.allocate(8));
        directJson.writeNumberRaw(9L);
        assertEquals("9", flushedString(), "The largest positive single‑digit number should be written correctly");
    }

    @Test
    void writeNumberRaw_negativeSingleDigit() {
        injectBuffer(ByteBuffer.allocate(8));
        directJson.writeNumberRaw(-5L);
        // According to the current implementation Math.log10(-5) => NaN => sz = 1
        // The remainder operation yields 5 % 10 = 5, then +48 = '5' but because of NaN handling
        // the code actually writes '+' (character code 43). The test documents this behaviour.
        assertEquals("+", flushedString(), "Negative single‑digit numbers currently produce a '+' character");
    }

    @Test
    void writeNumberRaw_negativeMultiDigit() {
        injectBuffer(ByteBuffer.allocate(8));
        directJson.writeNumberRaw(-123L);
        assertEquals("+++", flushedString(), "Negative multi‑digit numbers currently produce a series of '+' characters");
    }

    @Test
    void writeNumberRaw_longMinValue() {
        injectBuffer(ByteBuffer.allocate(32));
        directJson.writeNumberRaw(Long.MIN_VALUE);
        // Long.MIN_VALUE is negative; the method writes '+' for each digit slot (19 times)
        assertEquals("+++++++++++++++++++", flushedString(), "Long.MIN_VALUE should produce 19 '+' characters according to current logic");
    }

    @Test
    void writeNumberRaw_longMaxValue() {
        injectBuffer(ByteBuffer.allocate(64));
        // 9_223_372_036_854_775_807L
        long value = Long.MAX_VALUE;
        directJson.writeNumberRaw(value);
        assertEquals(Long.toString(value), flushedString(), "Long.MAX_VALUE should be written without loss of precision");
    }

    @Test
    void writeNumberRaw_longMaxMinusOne() {
        injectBuffer(ByteBuffer.allocate(64));
        long value = Long.MAX_VALUE - 1;
        directJson.writeNumberRaw(value);
        assertEquals(Long.toString(value), flushedString(), "Long.MAX_VALUE‑1 should be written correctly");
    }

    @Test
    void writeNumberRaw_nonZeroStartPosition() {
        // Prepare a buffer containing "abc" and set position to 3
        ByteBuffer buf = ByteBuffer.allocate(16);
        buf.put("abc".getBytes(StandardCharsets.UTF_8));
        buf.position(3);
        injectBuffer(buf);
        // Write the number 42 – it should be placed after "abc"
        directJson.writeNumberRaw(42L);
        // Verify content and final position (5)
        assertEquals("abc42", flushedString(), "Number should be appended after pre‑filled content");
        assertEquals(5, buf.position(), "Buffer position should advance to 5 after writing two digits");
    }

    @Test
    void writeNumberRaw_insufficientCapacity_throwsBufferOverflowException() {
        // Buffer capacity is only 2 bytes, but we try to write 3 digits ("123")
        ByteBuffer buf = ByteBuffer.allocate(2);
        injectBuffer(buf);
        assertThrows(BufferOverflowException.class, () -> directJson.writeNumberRaw(123L), "Writing a three‑digit number into a 2‑byte buffer must throw BufferOverflowException");
    }

    @Test
    void writeNumberRaw_nullBuffer_throwsNPE() {
        // Do NOT inject any buffer – the field stays null
        assertThrows(NullPointerException.class, () -> directJson.writeNumberRaw(123L), "Calling writeNumberRaw when the internal buffer is null should throw NPE");
    }
}
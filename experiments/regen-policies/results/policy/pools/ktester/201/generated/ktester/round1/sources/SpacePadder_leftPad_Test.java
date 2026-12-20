package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SpacePadder_leftPad_Test {

    private static Stream<Arguments> leftPadNonNullBufProvider() {
        return Stream.of(// s is null, desiredLength positive → only spaces
        Arguments.of(null, 5, "     "), // s is null, desiredLength zero → empty buffer
        Arguments.of(null, 0, ""), // s is null, desiredLength negative → no padding
        Arguments.of(null, -3, ""), // s non‑null, length < desiredLength → prepend spaces
        Arguments.of("abc", 5, "  abc"), // s length equals desiredLength → no padding
        Arguments.of("abcd", 4, "abcd"), // s length > desiredLength → no padding, string unchanged
        Arguments.of("abcdef", 4, "abcdef"));
    }

    private static Stream<Arguments> leftPadNullBufProvider() {
        return Stream.of(// buf null, s null
        Arguments.of(null, 5), // buf null, s non‑null
        Arguments.of("xyz", 3));
    }

    /**
     * Basic sanity check – pads a short string to the left.
     */
    @Test
    void smokeLeftPad() {
        StringBuilder buf = new StringBuilder();
        String s = "a";
        SpacePadder.leftPad(buf, s, 4);
        assertEquals("   a", buf.toString());
    }

    /**
     * When the input string is {@code null} the method should only emit the padding.
     */
    @Test
    void leftPadNullString() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 3);
        assertEquals("   ", buf.toString());
    }

    /**
     * If the desired length is less than or equal to the string length,
     * the original string must be returned unchanged (no padding).
     */
    @Test
    void leftPadLongerStringThanDesired() {
        StringBuilder buf = new StringBuilder();
        String s = "abcdef";
        SpacePadder.leftPad(buf, s, 4);
        assertEquals(s, buf.toString());
    }

    /**
     * Verify that the method correctly pads strings that require more than
     * the largest pre‑computed space block (i.e., > 32 characters).
     */
    @Test
    void leftPadLengthyPad() {
        StringBuilder buf = new StringBuilder();
        String s = "xyz";
        SpacePadder.leftPad(buf, s, 40);
        // 40 - 3 = 37 spaces
        assertEquals("                                     xyz", buf.toString());
    }

    /**
     * Edge case: desired length equals the string length – no padding should be added.
     */
    @Test
    void leftPadExactLength() {
        StringBuilder buf = new StringBuilder();
        String s = "test";
        SpacePadder.leftPad(buf, s, 4);
        assertEquals("test", buf.toString());
    }

    /**
     * Edge case: desired length is zero – the method should simply append the string.
     */
    @Test
    void leftPadZeroDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "zero";
        SpacePadder.leftPad(buf, s, 0);
        assertEquals("zero", buf.toString());
    }

    /**
     * Edge case: desired length is negative – the implementation treats it as “no padding”.
     * (Current implementation will compute a negative length for spacePad, which does nothing.)
     */
    @Test
    void leftPadNegativeDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "neg";
        SpacePadder.leftPad(buf, s, -5);
        assertEquals("neg", buf.toString());
    }

    /**
     * Test leftPad with a non‑null StringBuilder (covers null/nonnull s,
     * zero/positive/negative desiredLength).
     */
    @ParameterizedTest(name = "[{index}] s={0}, desiredLength={1}, expected=\"{2}\"")
    @MethodSource("leftPadNonNullBufProvider")
    void leftPad_WithNonNullBuf(String s, int desiredLength, String expected) {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString(), () -> String.format("Buffer content mismatch for s='%s', desiredLength=%d", s, desiredLength));
    }

    /**
     * Test leftPad when the StringBuilder argument is {@code null}.
     * The contract of the method (as exercised by the original code) results
     * in a NullPointerException when trying to invoke any method on the null buffer.
     */
    @ParameterizedTest(name = "[{index}] buf=null, s={0}, desiredLength={1}")
    @MethodSource("leftPadNullBufProvider")
    void leftPad_WithNullBuf(String s, int desiredLength) {
        StringBuilder buf = null;
        assertThrows(NullPointerException.class, () -> SpacePadder.leftPad(buf, s, desiredLength), () -> String.format("Expected NullPointerException for buf=null, s='%s', desiredLength=%d", s, desiredLength));
    }
}

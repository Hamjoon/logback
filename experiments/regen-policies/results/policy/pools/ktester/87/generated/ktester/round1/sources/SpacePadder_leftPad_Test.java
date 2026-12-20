package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SpacePadder_leftPad_Test {

    /**
     * Supplies the test matrix extracted from the JSON description.
     */
    private static Stream<Arguments> leftPadCases() {
        return Stream.of(// s is null and desiredLength is positive – only spaces should be added.
        Arguments.of("", null, 5, "     ", "null s, positive length"), // s is null and desiredLength is zero – no padding, buffer stays empty.
        Arguments.of("", null, 0, "", "null s, zero length"), // s is null and desiredLength is negative – method should not pad and leave buffer unchanged.
        Arguments.of("", null, -3, "", "null s, negative length"), // Empty string with positive desiredLength – buffer should contain only the required spaces.
        Arguments.of("", "", 5, "     ", "empty s, positive length"), // String length equals desiredLength – no padding should be added.
        Arguments.of("", "abc", 3, "abc", "exact length"), // desiredLength smaller than string length – method should not truncate, only append the string.
        Arguments.of("", "abc", 2, "abc", "desired < actual length"), // String shorter than desiredLength – two spaces should be added before the string.
        Arguments.of("", "abc", 5, "  abc", "shorter string, small pad"), // String much shorter than desiredLength – seven spaces should be added before the string.
        Arguments.of("", "abc", 10, "       abc", "shorter string, larger pad"), // Buffer already contains data – padding should be added after existing content and before the new string.
        Arguments.of("pre", "x", 5, "pre    x", "pre‑filled buffer"), // Null StringBuilder – method should throw NullPointerException when trying to append.
        Arguments.of(null, "test", 5, "NullPointerException", "null buffer"), // Longer string with moderate padding – 12 spaces should be added before the string.
        Arguments.of("", "longString", 20, "            longString", "moderate pad with long string"));
    }

    /**
     * Basic left‑padding – a single character padded to length 4.
     */
    @Test
    void leftPad_basic() {
        StringBuilder buf = new StringBuilder();
        String s = "a";
        SpacePadder.leftPad(buf, s, 4);
        assertEquals("   a", buf.toString(), "Expected three spaces followed by the original string");
    }

    /**
     * When the input string is {@code null} the method should only produce spaces.
     */
    @Test
    void leftPad_nullString() {
        StringBuilder buf = new StringBuilder();
        String s = null;
        SpacePadder.leftPad(buf, s, 2);
        assertEquals("  ", buf.toString(), "Null input should result in only the padding spaces");
    }

    /**
     * If the string is longer than the desired length no padding should be added.
     */
    @Test
    void leftPad_stringLongerThanDesired() {
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        SpacePadder.leftPad(buf, s, 2);
        assertEquals("abc", buf.toString(), "String longer than desired length must be left unchanged");
    }

    /**
     * Very large padding values should be handled correctly using the internal SPACES table.
     */
    @Test
    void leftPad_largePad() {
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        SpacePadder.leftPad(buf, s, 33);
        // 30 spaces + "abc"
        String expected = "                              abc";
        assertEquals(expected, buf.toString(), "Large padding should be built from the SPACES constants");
    }

    /**
     * Desired length of zero results in the original string unchanged.
     */
    @Test
    void leftPad_zeroDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "xyz";
        SpacePadder.leftPad(buf, s, 0);
        assertEquals("xyz", buf.toString(), "Zero desired length must not add any padding");
    }

    /**
     * Negative desired length is treated like zero – no padding is added.
     */
    @Test
    void leftPad_negativeDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "xyz";
        SpacePadder.leftPad(buf, s, -5);
        assertEquals("xyz", buf.toString(), "Negative desired length must not add any padding");
    }

    /**
     * Empty string with a positive desired length should produce only spaces.
     */
    @Test
    void leftPad_emptyString() {
        StringBuilder buf = new StringBuilder();
        String s = "";
        SpacePadder.leftPad(buf, s, 4);
        assertEquals("    ", buf.toString(), "Empty string should be padded to the requested length");
    }

    /**
     * Executes the exhaustive list of scenarios described in the JSON payload.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>initial buffer content (or {@code null})</li>
     *   <li>the string {@code s} (may be {@code null})</li>
     *   <li>the desired length</li>
     *   <li>the expected outcome – either the final buffer content or the
     *       name of an expected exception</li>
     *   <li>a short description used in the assertion message</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("leftPadCases")
    void leftPad_parameterised(String initialBuf, String s, int desiredLength, String expectedResult, String description) {
        // Prepare the StringBuilder according to the test data
        StringBuilder buf = (initialBuf == null) ? null : new StringBuilder(initialBuf);
        if ("NullPointerException".equals(expectedResult)) {
            // Expect a NPE when the buffer itself is null
            assertThrows(NullPointerException.class, () -> SpacePadder.leftPad(buf, s, desiredLength), description);
        } else {
            // Normal execution – no exception expected
            SpacePadder.leftPad(buf, s, desiredLength);
            assertEquals(expectedResult, buf.toString(), description);
        }
    }
}
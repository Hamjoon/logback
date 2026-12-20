package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SpacePadder_rightPad_Test {

    /**
     * Supplies the arguments for {@link #rightPad_variousScenarios}.
     */
    private static Stream<Arguments> provideRightPadScenarios() {
        return Stream.of(// 1. null string, positive desired length
        Arguments.of("null string, desiredLength=5", "", null, 5, "     "), // 2. null string, zero desired length
        Arguments.of("null string, desiredLength=0", "", null, 0, ""), // 3. short non‑null string, needs padding
        Arguments.of("\"abc\", desiredLength=5", "", "abc", 5, "abc  "), // 4. string length equals desired length
        Arguments.of("\"abc\", desiredLength=3", "", "abc", 3, "abc"), // 5. string longer than desired length
        Arguments.of("\"abcde\", desiredLength=3", "", "abcde", 3, "abcde"), // 6. empty (non‑null) string, positive desired length
        Arguments.of("\"\" (empty), desiredLength=4", "", "", 4, "    "), // 7. negative desired length with non‑null string
        Arguments.of("\"xyz\", desiredLength=-2", "", "xyz", -2, "xyz"), // 8. pre‑populated buffer, normal padding
        Arguments.of("\"pre\" buffer + \"xyz\", desiredLength=10", "pre", "xyz", 10, "prexyz       "), // 9. null string, negative desired length
        Arguments.of("null string, desiredLength=-5", "", null, -5, ""), // 10. empty string, zero desired length
        Arguments.of("\"\" (empty), desiredLength=0", "", "", 0, ""), // 11. empty string, negative desired length
        Arguments.of("\"\" (empty), desiredLength=-3", "", "", -3, ""), // 12. Unicode surrogate pair, padding required
        Arguments.of("\"😀\", desiredLength=5", "", "😀", 5, "😀   "), // 13. large desired length, forces use of SPACES array
        Arguments.of("\"ab\", desiredLength=20", "", "ab", 20, "ab                  "), // 14. buffer already contains spaces, null string
        Arguments.of("\"   \" buffer, null string, desiredLength=3", "   ", null, 3, "      "), // 15. desired length smaller than string length (no padding)
        Arguments.of("\"abc\", desiredLength=2", "", "abc", 2, "abc"));
    }

    /**
     * Supplies the arguments for {@link #rightPad_nullBuffer_throwsNullPointerException}.
     */
    private static Stream<Arguments> provideNullBufferScenarios() {
        return Stream.of(Arguments.of("null buffer, null string, desiredLength=5", null, 5), Arguments.of("null buffer, non‑null string, desiredLength=10", "sample", 10));
    }

    /**
     * Simple case where the string is shorter than the desired length.
     * Expected: the original string followed by the required number of spaces.
     */
    @Test
    void rightPad_smoke() {
        StringBuilder buf = new StringBuilder();
        String s = "a";
        SpacePadder.rightPad(buf, s, 4);
        assertEquals("a   ", buf.toString());
    }

    /**
     * When the supplied string is {@code null} the method should behave as if
     * an empty string was supplied – i.e. only spaces are appended.
     */
    @Test
    void rightPad_nullString() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 3);
        assertEquals("   ", buf.toString());
    }

    /**
     * If the string length is greater than or equal to the desired length no
     * padding should be added.
     */
    @Test
    void rightPad_longString() {
        StringBuilder buf = new StringBuilder();
        String s = "abcdef";
        // desired length smaller than actual length
        SpacePadder.rightPad(buf, s, 4);
        assertEquals(s, buf.toString());
        // reuse the buffer
        buf.setLength(0);
        // exact length
        SpacePadder.rightPad(buf, s, 6);
        assertEquals(s, buf.toString());
    }

    /**
     * Verify that the method correctly pads a relatively long string using the
     * pre‑computed {@code SPACES} array (covers the 33‑character example from
     * the original test suite).
     */
    @Test
    void rightPad_lengthyPad() {
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        SpacePadder.rightPad(buf, s, 33);
        assertEquals("abc                              ", buf.toString());
    }

    /**
     * Desired length of zero should result in the original string unchanged.
     */
    @Test
    void rightPad_zeroDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "xyz";
        SpacePadder.rightPad(buf, s, 0);
        assertEquals("xyz", buf.toString());
    }

    /**
     * Desired length equal to the string length should also leave the buffer
     * unchanged.
     */
    @Test
    void rightPad_exactLength() {
        StringBuilder buf = new StringBuilder();
        String s = "test";
        SpacePadder.rightPad(buf, s, 4);
        assertEquals("test", buf.toString());
    }

    /**
     * Executes a series of scenarios derived from the JSON test matrix.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a human‑readable description (used as the test name)</li>
     *   <li>the initial content of the {@link StringBuilder} buffer</li>
     *   <li>the string {@code s} to be padded (may be {@code null})</li>
     *   <li>the desired total length after padding</li>
     *   <li>the expected final buffer content</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideRightPadScenarios")
    void rightPad_variousScenarios(String description, String initialBuffer, String s, int desiredLength, String expected) {
        // Arrange
        StringBuilder buf = new StringBuilder(initialBuffer);
        // Act
        SpacePadder.rightPad(buf, s, desiredLength);
        // Assert
        assertEquals(expected, buf.toString(), () -> "Failed scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] Null buffer throws NPE")
    @MethodSource("provideNullBufferScenarios")
    void rightPad_nullBuffer_throwsNullPointerException(String description, String s, int desiredLength) {
        // Arrange
        StringBuilder buf = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> SpacePadder.rightPad(buf, s, desiredLength), () -> "Expected NullPointerException for scenario: " + description);
    }
}
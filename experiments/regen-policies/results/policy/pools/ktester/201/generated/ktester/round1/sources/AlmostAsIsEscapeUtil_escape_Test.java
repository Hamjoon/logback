package ch.qos.logback.core.pattern.util;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AlmostAsIsEscapeUtil_escape_Test {

    private AlmostAsIsEscapeUtil util;

    /**
     * The constant escape set required for filename patterns.
     */
    private static final String FIXED_ESCAPE_CHARS = "%)";

    //     @BeforeEach
    void setupBeforeEach() {
        util = new AlmostAsIsEscapeUtil();
    }

    /**
     * Supplies the arguments for {@link #escapeForwardsFixedEscapeChars_NoException}.
     *
     * <p>Each entry mirrors a JSON test case where no exception is expected.</p>
     */
    private static Stream<Arguments> provideEscapeNoExceptionCases() {
        // Typical non‑empty buffer, arbitrary escapeChars argument
        // Empty buffer, escapeChars already equals the constant
        // null escapeChars argument and negative pointer
        return Stream.of(// 1
        Arguments.of("%", "abc", 'x', 5), // 2
        Arguments.of(")", "", 'a', 0), // 3
        Arguments.of(null, "nullTest", 'n', -1));
    }

    /**
     * Delegates to {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}
     * using the fixed escape characters {@code "%)"}.
     *
     * <p>The method does **not** perform any validation on the {@code escapeChars}
     * argument – it is simply ignored – because the contract of this class is to
     * treat the escape set as immutable.</p>
     *
     * @param escapeChars ignored; kept for API compatibility
     * @param buf         the buffer to which characters are appended
     * @param next        the next character to be processed (already consumed)
     * @param pointer     the current position in the original pattern (unused here)
     */
//     @Override
//     public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
//         // Forward the call with the constant escape set; ignore the supplied one.
//         super.escape(FIXED_ESCAPE_CHARS, buf, next, pointer);
//     }

    /**
     * The {@code escape} implementation in {@link AlmostAsIsEscapeUtil}
     * delegates to {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}
     * with the escape characters "%)" (percent and right parenthesis).
     * This test verifies that a character that is part of the escape set
     * (right parenthesis) is correctly escaped (prefixed with a back‑slash).
     */
//     @Test
//     void shouldEscapeRightParenthesis() {
//         // GIVEN
//         StringBuffer buf = new StringBuffer();
//         // ')'
//         char next = CoreConstants.RIGHT_PARENTHESIS_CHAR;
//         // start of the buffer
//         int pointer = 0;
//         // WHEN
//         // the first argument is ignored by the implementation
//         util.escape(null, buf, next, pointer);
//         // THEN
//         String expected = "\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR;
//         assertEquals(expected, buf.toString(), "The right parenthesis should be escaped with a backslash");
//     }

    /**
     * Verify that a character not present in the escape set is appended unchanged.
     */
    @Test
    void shouldNotEscapeNonEscapeCharacter() {
        // GIVEN
        StringBuffer buf = new StringBuffer();
        // not part of "%)"
        char next = 'x';
        int pointer = 0;
        // WHEN
        util.escape(null, buf, next, pointer);
        // THEN
        assertEquals("x", buf.toString(), "A character not in the escape set should be appended unchanged");
    }

    /**
     * Verify that the percent character, which is also part of the escape set,
     * is escaped correctly.
     */
//     @Test
//     void shouldEscapePercentCharacter() {
//         // GIVEN
//         StringBuffer buf = new StringBuffer();
//         // '%'
//         char next = CoreConstants.PERCENT_CHAR;
//         int pointer = 0;
//         // WHEN
//         util.escape(null, buf, next, pointer);
//         // THEN
//         String expected = "\\" + CoreConstants.PERCENT_CHAR;
//         assertEquals(expected, buf.toString(), "The percent character should be escaped with a backslash");
//     }

    /**
     * Parameterised test that covers the cases where the method should forward
     * the constant escape string "%)" to the superclass while leaving the other
     * arguments untouched. The {@code next} character in these cases is *not*
     * part of the escape set, therefore the buffer is expected to contain the
     * original content followed by {@code next}.
     */
    @ParameterizedTest(name = "[{index}] escapeChars={0}, buf=\"{1}\", next=''{2}'', pointer={3}")
    @MethodSource("provideEscapeNoExceptionCases")
    void escapeForwardsFixedEscapeChars_NoException(String escapeChars, String initialBuf, char next, int pointer) {
        // GIVEN
        StringBuffer buf = new StringBuffer(initialBuf);
        // WHEN / THEN
        assertDoesNotThrow(() -> util.escape(escapeChars, buf, next, pointer), "Method should not throw for non‑null buffer");
        // The buffer should contain the original content plus the (unescaped) next character
        String expected = initialBuf + next;
        assertEquals(expected, buf.toString(), "Buffer content should be unchanged except for appending the next character");
    }

    /**
     * Verifies that a {@code null} {@link StringBuffer} is passed straight to the
     * superclass, resulting in a {@link NullPointerException}. This confirms
     * that {@code AlmostAsIsEscapeUtil.escape} performs no internal null‑check.
     */
    @Test
    void escape_NullBuffer_throwsNullPointerException() {
        // GIVEN
        StringBuffer buf = null;
        char next = 'c';
        int pointer = 2;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> util.escape("anything", buf, next, pointer), "Passing a null buffer should propagate the NPE from the superclass");
    }
}
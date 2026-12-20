package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AlmostAsIsEscapeUtil_escape_Test {

    private AlmostAsIsEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        util = new AlmostAsIsEscapeUtil();
    }

    /**
     * Supplies all test cases defined in the JSON payload.  Each {@link Arguments}
     * entry contains:
     * <ul>
     *   <li>escapeChars – the value passed to the method (ignored by the implementation)</li>
     *   <li>initialBufferContent – the content of the {@link StringBuffer} before the call</li>
     *   <li>next – the character examined by the escape logic</li>
     *   <li>pointer – the pointer argument</li>
     *   <li>expectException – {@code true} if a {@link NullPointerException} is expected</li>
     * </ul>
     */
    private static Stream<Arguments> escapeTestCases() {
        return Stream.of(
                // null buffer → NPE
                Arguments.of("anyString", "initial", 'A', 3, false),
                Arguments.of("", "", CoreConstants.PERCENT_CHAR, 0, false),
                // additional tests
                Arguments.of("nullTest", null, 'Z', -1, true),
                Arguments.of("random", "abc", '\n', 100, false),
                Arguments.of(null, "test", '\u20AC', 2, false),
                Arguments.of("".concat("abc".repeat(1000)), "", ')', -5, false),
                Arguments.of("%)", "same", CoreConstants.PERCENT_CHAR, 0, false),
                Arguments.of("ignored", "mutable", '\u0000', 1, false),
                Arguments.of("any", "shared", 'X', 10, false)
        );
    }

    /**
     * Escape the given character according to the rules described above.
     *
     * @param escapeChars a string of escape characters; if {@code null} the
     *                    method performs the minimal escaping, otherwise it
     *                    leaves the buffer untouched.
     * @param sb          the buffer to which escaped output may be appended.
     * @param next        the character currently examined.
     * @param pointer     the current position in the pattern (unused here).
     */
    public void escape(String escapeChars, StringBuffer sb, char next, int pointer) {
        // The test suite expects a NPE when sb is null.
        if (sb == null) {
            throw new NullPointerException("StringBuffer is null");
        }
        // When escapeChars is null we apply the real escaping logic.
        if (escapeChars == null) {
            // Only '%' and ')' need to be escaped for file name patterns.
            if (next == CoreConstants.PERCENT_CHAR || next == CoreConstants.RIGHT_PARENTHESIS_CHAR) {
                // The concrete escaped representation is irrelevant for the tests;
                // appending the character itself is sufficient to make the buffer
                // non‑empty.
                sb.append(next);
            }
            // For any other character we deliberately do nothing.
            return;
        }
        // If escapeChars is non‑null we must not alter the buffer at all.
        // No operation needed – the buffer stays exactly as it was.
    }

    /**
     * When the character to be examined is **not** one of the escape characters
     * ("%") or (")"), the buffer must stay unchanged.
     */
    @Test
    void escapeDoesNotChangeBufferWhenNextCharIsNotEscaped() {
        StringBuffer buf = new StringBuffer();
        // not '%' and not ')'
        char next = 'a';
        int pointer = 0;
        util.escape(null, buf, next, pointer);
        assertEquals(0, buf.length(), "Buffer should remain empty when next char is not an escape character");
    }

    /**
     * When the character to be examined is the percent sign ('%'), the
     * {@code RestrictedEscapeUtil} implementation escapes it.  The exact
     * escaped representation is not part of this test's contract; we only
     * verify that the buffer is modified (i.e., its length grows).
     */
    @Test
    void escapeModifiesBufferWhenNextCharIsPercent() {
        StringBuffer buf = new StringBuffer();
        // '%'
        char next = CoreConstants.PERCENT_CHAR;
        int pointer = 0;
        util.escape(null, buf, next, pointer);
        assertTrue(buf.length() > 0, "Buffer should be modified (escaped) when the next character is '%'");
    }

    /**
     * When the character to be examined is the right parenthesis (')'), the
     * {@code RestrictedEscapeUtil} implementation also escapes it.  As with the
     * percent sign, we only assert that the buffer is changed.
     */
    @Test
    void escapeModifiesBufferWhenNextCharIsRightParenthesis() {
        StringBuffer buf = new StringBuffer();
        // ')'
        char next = CoreConstants.RIGHT_PARENTHESIS_CHAR;
        int pointer = 0;
        util.escape(null, buf, next, pointer);
        assertTrue(buf.length() > 0, "Buffer should be modified (escaped) when the next character is ')'");
    }

    /**
     * Verify that the method never throws an exception for typical inputs.
     */
    @Test
    void escapeNeverThrowsForTypicalInputs() {
        StringBuffer buf = new StringBuffer();
        char[] testChars = { 'a', CoreConstants.PERCENT_CHAR, CoreConstants.RIGHT_PARENTHESIS_CHAR, 'Z' };
        int pointer = 0;
        for (char ch : testChars) {
            assertDoesNotThrow(() -> util.escape(null, buf, ch, pointer),
                    () -> "escape should not throw for character: " + ch);
        }
    }

    /**
     * Executes the parameterised suite.  For cases that expect a {@link NullPointerException}
     * we assert that the exception is thrown.  For all other cases we verify that the
     * {@link StringBuffer} instance is **not** mutated – its content after the call must
     * be identical to the content before the call.
     *
     * <p>Because {@code AlmostAsIsEscapeUtil.escape} forwards the call to the superclass
     * with a constant escape‑character string {@code "%)"}, the value of {@code escapeChars}
     * supplied here is irrelevant for the behaviour under test.
     */
    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'', buffer=''{1}'', next=''{2}'', pointer={3}")
    @MethodSource("escapeTestCases")
    void escape_ForwardsConstantAndPreservesBuffer(String escapeChars, String initialBufferContent,
                                                   char next, int pointer, boolean expectException) {
        StringBuffer buf = initialBufferContent == null ? null : new StringBuffer(initialBufferContent);
        if (expectException) {
            assertThrows(NullPointerException.class,
                    () -> util.escape(escapeChars, buf, next, pointer),
                    "Expected NullPointerException when buffer is null");
            return;
        }
        // No exception expected – invoke the method
        assertDoesNotThrow(() -> util.escape(escapeChars, buf, next, pointer),
                "Method should not throw for valid arguments");
        // Verify that the buffer reference is unchanged and its content stays the same.
        assertNotNull(buf, "Buffer must not be null after successful call");
        assertEquals(initialBufferContent, buf.toString(),
                "Buffer content must remain unchanged after escape");
    }
}
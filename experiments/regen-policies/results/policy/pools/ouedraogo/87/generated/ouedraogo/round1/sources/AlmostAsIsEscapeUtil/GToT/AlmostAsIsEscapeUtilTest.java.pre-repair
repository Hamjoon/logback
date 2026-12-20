package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AlmostAsIsEscapeUtil}.
 *
 * <p>The class under test overrides {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}
 * and forwards the call to {@code super.escape} with a fixed set of characters
 * (percent and right parenthesis). The behaviour of the superclass is to prepend
 * a back‑slash (the escape character defined in {@link CoreConstants#ESCAPE_CHAR})
 * when the {@code next} character is present in the supplied {@code escapeChars}
 * string.</p>
 *
 * <p>These tests therefore verify that:</p>
 * <ul>
 *   <li>The method correctly escapes ‘%’ and ‘)’ characters.</li>
 *   <li>Characters other than ‘%’ and ‘)’ are not escaped.</li>
 *   <li>The supplied {@code escapeChars} argument is ignored (the method always
 *       uses the constant set defined by the implementation).</li>
 *   <li>Null {@code StringBuffer} results in a {@link NullPointerException}.</li>
 *   <li>Various {@code pointer} values do not affect the escaping logic.</li>
 * </ul>
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that invokes {@code escape} on a fresh {@link AlmostAsIsEscapeUtil}
     * instance and returns the resulting {@link StringBuffer} content.
     */
    private String invokeEscape(char nextChar, int pointer, String escapeChars) {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape(escapeChars, sb, nextChar, pointer);
        return sb.toString();
    }

    @Test
    public void testEscapesPercentCharacter() {
        // '%' is one of the two characters that must be escaped.
        String result = invokeEscape('%', 0, "anyStringWillBeIgnored");
        // Expected: back‑slash followed by '%'
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, result);
    }

    @Test
    public void testEscapesRightParenthesisCharacter() {
        // ')' is the other character that must be escaped.
        String result = invokeEscape(CoreConstants.RIGHT_PARENTHESIS_CHAR, 5, null);
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, result);
    }

    @Test
    public void testDoesNotEscapeOtherCharacters() {
        // A character that is NOT in the escape set should be appended unchanged.
        char[] nonEscaped = {'a', 'Z', '0', '-', CoreConstants.LEFT_PARENTHESIS_CHAR,
                             CoreConstants.CURLY_LEFT, CoreConstants.CURLY_RIGHT,
                             CoreConstants.DOT, CoreConstants.COMMA_CHAR};

        for (char ch : nonEscaped) {
            String result = invokeEscape(ch, 10, "ignored");
            assertEquals(String.valueOf(ch), result);
        }
    }

    @Test
    public void testEscapeIgnoresProvidedEscapeCharsParameter() {
        // Even if we pass a string that contains characters like 'a' or 'b',
        // only '%' and ')' should be escaped.
        String result1 = invokeEscape('a', 0, "%a)");
        assertEquals("a", result1); // 'a' not escaped

        String result2 = invokeEscape('%', 0, "abc");
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, result2); // still escaped
    }

    @Test
    public void testMultipleEscapesAccumulateInBuffer() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        // Sequence: normal char, percent, right parenthesis, normal char
        util.escape("", sb, 'x', 0);
        util.escape("", sb, '%', 1);
        util.escape("", sb, CoreConstants.RIGHT_PARENTHESIS_CHAR, 2);
        util.escape("", sb, 'y', 3);

        String expected = "x"
                + "\\" + CoreConstants.PERCENT_CHAR
                + "\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR
                + "y";
        assertEquals(expected, sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testNullBufferThrowsNPE() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        // Passing null should trigger a NPE from the superclass implementation.
        util.escape("", null, '%', 0);
    }

    @Test
    public void testVariousPointerValuesDoNotAffectEscaping() {
        // The pointer argument is not used by the current implementation,
        // but we verify that changing it does not change the outcome.
        for (int pointer = -10; pointer <= 10; pointer++) {
            String result = invokeEscape('%', pointer, null);
            assertEquals("\\" + CoreConstants.PERCENT_CHAR, result);
        }
    }
}

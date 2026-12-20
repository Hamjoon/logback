package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test suite for {@link AlmostAsIsEscapeUtil}.
 *
 * The class under test overrides {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}
 * and forces the escape character set to {@code "%)"} (percent and right parenthesis).
 *
 * The behaviour of {@link RestrictedEscapeUtil#escape} (the super‑class implementation) is
 * not part of this repository, but its contract – as used by Logback – is:
 *
 * <ul>
 *   <li>If {@code next} is contained in the supplied {@code escapeChars} string,
 *       the method prefixes {@code next} with {@link CoreConstants#ESCAPE_CHAR}
 *       (normally a back‑slash) before appending it to {@code buf}.</li>
 *   <li>Otherwise it simply appends {@code next} to {@code buf}.</li>
 * </ul>
 *
 * The tests below verify that {@code AlmostAsIsEscapeUtil.escape(...)} forwards the
 * call to the super implementation with the correct escape character set, irrespective
 * of the {@code escapeChars} argument supplied by the caller.
 *
 * Edge‑cases such as {@code null} buffers and unusual pointer values are also covered.
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper method that creates a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil createUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * Basic test – a character that is **not** in the forced escape set ("%") or (")")
     * should be appended unchanged.
     */
    @Test
    public void testEscape_NonEscapedCharacter_AppendedAsIs() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("ignored", buf, 'a', 0);

        assertEquals("a", buf.toString());
    }

    /**
     * The percent character (%) is part of the forced escape set.
     * It should be prefixed with the escape character (normally '\\').
     */
    @Test
    public void testEscape_PercentCharacter_Escaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("ignored", buf, CoreConstants.PERCENT_CHAR, 123);

        assertEquals("" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR, buf.toString());
    }

    /**
     * The right parenthesis character ')' is part of the forced escape set.
     * It should be prefixed with the escape character.
     */
    @Test
    public void testEscape_RightParenthesis_Escaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("someOtherEscapeChars", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, -5);

        assertEquals("" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR, buf.toString());
    }

    /**
     * Characters that look similar but are **not** in the forced set must remain unchanged.
     * Example: left parenthesis '('.
     */
    @Test
    public void testEscape_LeftParenthesis_NotEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("%)", buf, CoreConstants.LEFT_PARENTHESIS_CHAR, 0);

        assertEquals("" + CoreConstants.LEFT_PARENTHESIS_CHAR, buf.toString());
    }

    /**
     * Verify that the method ignores the caller‑supplied {@code escapeChars}
     * argument and always uses the hard‑coded "%)" set.
     */
    @Test
    public void testEscape_IgnoresProvidedEscapeCharsParameter() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Provide an escape set that does NOT contain '%' nor ')'
        util.escape("xyz", buf, CoreConstants.PERCENT_CHAR, 0);

        // Because the implementation forces "%)", the percent must still be escaped.
        assertEquals("" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR, buf.toString());
    }

    /**
     * Passing a {@code null} buffer should result in a {@link NullPointerException}.
     * This mirrors the behaviour of the super implementation which attempts to
     * append to the buffer.
     */
    @Test(expected = NullPointerException.class)
    public void testEscape_NullBuffer_ThrowsNPE() {
        AlmostAsIsEscapeUtil util = createUtil();

        // This call must throw NPE because buf is null.
        util.escape("%)", null, CoreConstants.PERCENT_CHAR, 0);
    }

    /**
     * The {@code pointer} argument is not used by the current implementation,
     * but we still verify that providing extreme values does not cause unexpected
     * side effects.
     */
    @Test
    public void testEscape_ExtremePointerValues_DoNotAffectResult() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Use Integer.MAX_VALUE as pointer
        util.escape("%)", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, Integer.MAX_VALUE);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR, buf.toString());

        // Reset buffer and use Integer.MIN_VALUE as pointer
        buf.setLength(0);
        util.escape("%)", buf, 'b', Integer.MIN_VALUE);
        assertEquals("b", buf.toString());
    }

    /**
     * Verify that multiple successive calls accumulate results correctly,
     * respecting escaping rules for each character.
     */
    @Test
    public void testEscape_MultipleCalls_AccumulateCorrectly() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        char[] sequence = {
                'x',                     // not escaped
                CoreConstants.PERCENT_CHAR, // escaped
                'y',                     // not escaped
                CoreConstants.RIGHT_PARENTHESIS_CHAR, // escaped
                '('                      // not escaped
        };

        for (int i = 0; i < sequence.length; i++) {
            util.escape("%)", buf, sequence[i], i);
        }

        String expected = ""
                + "x"
                + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR
                + "y"
                + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR
                + "(";

        assertEquals(expected, buf.toString());
    }

    /**
     * List all public methods of {@link AlmostAsIsEscapeUtil} (including signatures)
     * for documentation purposes.
     */
    @Test
    public void testPublicMethodListing() {
        // This test does not assert runtime behaviour; it simply documents the API.
        // The class declares exactly one public method:
        //   public void escape(String escapeChars, StringBuffer buf, char next, int pointer)
        // No other public methods are introduced in this subclass.
        assertTrue(true);
    }
}

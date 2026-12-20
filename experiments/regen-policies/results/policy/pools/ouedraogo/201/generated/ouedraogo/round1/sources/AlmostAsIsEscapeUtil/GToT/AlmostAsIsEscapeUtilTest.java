package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AlmostAsIsEscapeUtil}.
 *
 * The class under test simply forwards the call to {@link RestrictedEscapeUtil}
 * with a fixed set of escape characters – the percent sign ('%') and the right
 * parenthesis (')').  The behaviour of {@link RestrictedEscapeUtil#escape}
 * (in the Logback source) is to prepend the {@link CoreConstants#ESCAPE_CHAR}
 * (a back‑slash) to any character that appears in the supplied {@code escapeChars}
 * string.  These tests therefore verify:
 *
 * <ul>
 *   <li>that only '%' and ')' are escaped;</li>
 *   <li>that other characters are left untouched;</li>
 *   <li>that the method correctly appends to an existing {@link StringBuffer};</li>
 *   <li>that the supplied {@code escapeChars} argument is ignored;</li>
 *   <li>that a {@code null} buffer results in a {@link NullPointerException};</li>
 *   <li>that the {@code pointer} argument has no effect on the outcome.</li>
 * </ul>
 *
 * The tests use real instances – no mocking or subclassing of library classes
 * is performed, in accordance with the constraints.
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil createUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * Verify that the percent character is escaped by prefixing it with the
     * escape character defined in {@link CoreConstants#ESCAPE_CHAR}.
     */
    @Test
    public void escape_percentCharacter_isEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("ignored", buf, CoreConstants.PERCENT_CHAR, 0);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Percent should be escaped", expected, buf.toString());
    }

    /**
     * Verify that the right parenthesis character is escaped.
     */
    @Test
    public void escape_rightParenthesis_isEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("ignored", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 123);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals("Right parenthesis should be escaped", expected, buf.toString());
    }

    /**
     * Characters that are not in the escape set must be left unchanged.
     */
    @Test
    public void escape_nonEscapedCharacter_isNotModified() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        char[] nonEscaped = {'a', 'b', '1', '-', CoreConstants.LEFT_PARENTHESIS_CHAR,
                CoreConstants.CURLY_LEFT, CoreConstants.CURLY_RIGHT};

        for (char ch : nonEscaped) {
            util.escape("ignored", buf, ch, 0);
        }

        assertEquals("Buffer should stay empty for non‑escaped characters", "", buf.toString());
    }

    /**
     * The method must correctly append to a pre‑populated buffer.
     */
    @Test
    public void escape_appendsToExistingBuffer() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("prefix-");

        util.escape("ignored", buf, CoreConstants.PERCENT_CHAR, 0);
        util.escape("ignored", buf, 'x', 0); // non‑escaped char – should not change buffer
        util.escape("ignored", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);

        String expected = "prefix-"
                + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR
                + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;

        assertEquals("Escaped characters must be appended to the existing content", expected, buf.toString());
    }

    /**
     * The {@code escapeChars} argument supplied to this method is ignored; the
     * implementation always uses \"%\" and \")\".  This test proves that passing a
     * different string does not affect the outcome.
     */
    @Test
    public void escape_ignoresProvidedEscapeCharsArgument() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Provide a bogus escapeChars string that would normally cause different
        // behaviour if it were honoured.
        util.escape("XYZ", buf, CoreConstants.PERCENT_CHAR, 0);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("EscapeChars argument should be ignored", expected, buf.toString());
    }

    /**
     * The {@code pointer} argument is not used by the implementation, but we
     * still verify that extreme values do not cause unexpected side effects.
     */
    @Test
    public void escape_variousPointerValues_haveNoEffect() {
        AlmostAsIsEscapeUtil util = createUtil();

        int[] pointers = { -1, 0, 1, Integer.MAX_VALUE, Integer.MIN_VALUE };
        for (int p : pointers) {
            StringBuffer buf = new StringBuffer();
            util.escape("ignored", buf, CoreConstants.PERCENT_CHAR, p);
            String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
            assertEquals("Pointer value " + p + " should not affect escaping", expected, buf.toString());
        }
    }

    /**
     * Passing {@code null} for the buffer must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void escape_nullBuffer_throwsNPE() {
        AlmostAsIsEscapeUtil util = createUtil();
        util.escape("ignored", null, CoreConstants.PERCENT_CHAR, 0);
    }

    /**
     * Multiple consecutive calls should correctly escape each character
     * independently and accumulate the results.
     */
    @Test
    public void escape_multipleCalls_accumulatesEscapedCharacters() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        char[] sequence = { CoreConstants.PERCENT_CHAR, 'a', CoreConstants.RIGHT_PARENTHESIS_CHAR,
                CoreConstants.PERCENT_CHAR, CoreConstants.RIGHT_PARENTHESIS_CHAR };

        for (char ch : sequence) {
            util.escape("ignored", buf, ch, 0);
        }

        String expected = ""
                + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR   // escaped %
                + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR // escaped )
                + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR   // escaped %
                + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR; // escaped )

        // Note: the non‑escaped 'a' contributes nothing to the buffer.
        assertEquals("All escaped characters should be accumulated", expected, buf.toString());
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper to create a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil createUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * When the next character is the percent sign ('%'), the util should escape it
     * by prefixing the escape character (CoreConstants.ESCAPE_CHAR, i.e. '\\').
     */
    @Test
    public void escape_percentCharacter_isEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("prefix");
        char next = CoreConstants.PERCENT_CHAR; // '%'

        util.escape(null, buf, next, 0);

        // Expected: original content + escape char + '%'
        String expected = "prefix" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals(expected, buf.toString());
    }

    /**
     * When the next character is the right parenthesis (')'), it must be escaped.
     */
    @Test
    public void escape_rightParenthesis_isEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        char next = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'

        util.escape(null, buf, next, 0);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals(expected, buf.toString());
    }

    /**
     * Characters that are *not* in the allowed escape set should be appended unchanged.
     */
    @Test
    public void escape_otherCharacter_isNotEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("start-");
        char next = 'A';

        util.escape(null, buf, next, 0);

        // No escaping, just the character itself is appended
        assertEquals("start-A", buf.toString());
    }

    /**
     * The left parenthesis '(' has special meaning only when preceded by '%'.
     * Since AlmostAsIsEscapeUtil only escapes '%' and ')', '(' must remain unchanged.
     */
    @Test
    public void escape_leftParenthesis_isNotEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        char next = CoreConstants.LEFT_PARENTHESIS_CHAR; // '('

        util.escape(null, buf, next, 0);

        assertEquals("" + CoreConstants.LEFT_PARENTHESIS_CHAR, buf.toString());
    }

    /**
     * Passing a null StringBuffer should result in a NullPointerException,
     * mirroring the behaviour of the superclass implementation.
     */
    @Test(expected = NullPointerException.class)
    public void escape_nullBuffer_throwsNPE() {
        AlmostAsIsEscapeUtil util = createUtil();
        util.escape(null, null, 'x', 0);
    }

    /**
     * The first argument (escapeChars) is ignored by AlmostAsIsEscapeUtil; providing
     * a non‑null value should not affect the outcome.
     */
    @Test
    public void escape_nonNullEscapeCharsArgument_isIgnored() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        char next = CoreConstants.PERCENT_CHAR; // '%'

        // Provide a dummy escape string that would normally cause different behaviour
        util.escape("dummy", buf, next, 0);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals(expected, buf.toString());
    }

    /**
     * Verify that the pointer argument does not influence escaping for the
     * characters we care about. This test simply ensures the method does not
     * throw or misbehave when a non‑zero pointer is supplied.
     */
    @Test
    public void escape_withNonZeroPointer_behavesSame() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        char next = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'

        util.escape(null, buf, next, 42); // arbitrary non‑zero pointer

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals(expected, buf.toString());
    }
}

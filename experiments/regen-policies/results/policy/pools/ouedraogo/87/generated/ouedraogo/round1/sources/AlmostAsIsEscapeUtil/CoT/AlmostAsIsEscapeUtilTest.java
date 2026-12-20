package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AlmostAsIsEscapeUtil}.
 *
 * The class under test only overrides {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}
 * and delegates to {@code super.escape} with a fixed set of characters ("%") and (")").
 *
 * The tests therefore verify:
 * <ul>
 *   <li>the method correctly escapes the characters {@code %} and {@code )}</li>
 *   <li>characters not listed are left unchanged</li>
 *   <li>the first argument {@code escapeChars} supplied by the caller is ignored</li>
 *   <li>the method works with existing buffer content and various pointer values</li>
 *   <li>edge‑case handling such as a {@code null} buffer</li>
 * </ul>
 *
 * Note: {@link RestrictedEscapeUtil#escape} (the superclass) follows the Logback convention
 * of prefixing characters that need escaping with the back‑slash character
 * {@code '\\'}. The tests are written against this documented behaviour.
 */
public class AlmostAsIsEscapeUtilTest {

    /** Helper to create a fresh instance of the class under test. */
    private AlmostAsIsEscapeUtil createUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * The escape utility must escape the percent character ('%')
     * by prefixing it with a backslash.
     */
    @Test
    public void testEscapeEscapesPercent() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // The first argument (escapeChars) is deliberately set to something else
        // to verify that AlmostAsIsEscapeUtil ignores it.
        util.escape("xyz", buf, CoreConstants.PERCENT_CHAR, 0);

        // Expected result is a backslash followed by the percent sign.
        assertEquals("\\%", buf.toString());
    }

    /**
     * The escape utility must escape the right parenthesis character (')')
     * by prefixing it with a backslash.
     */
    @Test
    public void testEscapeEscapesRightParenthesis() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);

        assertEquals("\\)", buf.toString());
    }

    /**
     * Characters that are not part of the hard‑coded escape set ("%") and (")")
     * must be appended unchanged.
     */
    @Test
    public void testEscapeLeavesOtherCharactersUntouched() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        char[] notEscaped = {'a', '1', '-', '_', CoreConstants.LEFT_PARENTHESIS_CHAR,
                CoreConstants.CURLY_LEFT, CoreConstants.CURLY_RIGHT};

        for (char c : notEscaped) {
            util.escape(null, buf, c, 0);
        }

        // Build the expected string (the characters concatenated in order)
        StringBuilder expected = new StringBuilder();
        for (char c : notEscaped) {
            expected.append(c);
        }

        assertEquals(expected.toString(), buf.toString());
    }

    /**
     * Verify that the {@code escapeChars} argument supplied by the caller
     * does not influence the behaviour – only '%' and ')' are ever escaped.
     */
    @Test
    public void testEscapeIgnoresCallerEscapeCharsArgument() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Caller tries to escape 'x' and 'y' only
        util.escape("xy", buf, 'x', 0);
        util.escape("xy", buf, 'y', 0);
        // Now escape a percent – it must still be escaped
        util.escape("xy", buf, CoreConstants.PERCENT_CHAR, 0);
        // And a right parenthesis – it must also be escaped
        util.escape("xy", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);

        assertEquals("xy\\%\\)", buf.toString());
    }

    /**
     * The method should correctly append to an already‑populated buffer.
     */
    @Test
    public void testEscapeAppendsToExistingBuffer() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("prefix-");

        util.escape(null, buf, CoreConstants.PERCENT_CHAR, 10);
        util.escape(null, buf, 'Z', 11);
        util.escape(null, buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 12);

        assertEquals("prefix-\\%Z\\)", buf.toString());
    }

    /**
     * The {@code pointer} argument does not affect escaping logic;
     * different values must yield the same result.
     */
    @Test
    public void testEscapeWithVariousPointerValues() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(null, buf1, CoreConstants.PERCENT_CHAR, -1);
        util.escape(null, buf2, CoreConstants.PERCENT_CHAR, 999);

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\%", buf1.toString());
    }

    /**
     * Passing a {@code null} {@link StringBuffer} should result in a
     * {@link NullPointerException} as the underlying implementation attempts to
     * append to it.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeNullBufferThrowsNPE() {
        AlmostAsIsEscapeUtil util = createUtil();
        util.escape(null, null, CoreConstants.PERCENT_CHAR, 0);
    }
}

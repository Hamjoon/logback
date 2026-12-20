package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AlmostAsIsEscapeUtil}.
 *
 * The class under test delegates to {@link RestrictedEscapeUtil}
 * but restricts the characters that may be escaped to the percent sign
 * ('%') and the right parenthesis (')'). These tests verify that
 *
 * 1. Only the two allowed characters are escaped.
 * 2. The escape method ignores the first argument (the user‑supplied
 *    escape character list) and always uses the fixed set.
 * 3. The method behaves correctly for successive calls and for edge
 *    cases such as a {@code null} buffer.
 *
 * The implementation of {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)}
 * prefixes a character that needs escaping with {@link CoreConstants#ESCAPE_CHAR}
 * (the back‑slash '\\'). The tests therefore check for that exact prefix.
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil newUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * Verifies that a percent character ('%') is escaped.
     */
    @Test
    public void testEscapePercentCharacter() {
        AlmostAsIsEscapeUtil util = newUtil();
        StringBuffer buf = new StringBuffer("prefix");
        char next = CoreConstants.PERCENT_CHAR; // '%'
        int pointer = buf.length(); // position where the character would be appended

        util.escape("anyStringWillBeIgnored", buf, next, pointer);

        // Expected: original text + ESCAPE_CHAR + '%'
        String expected = "prefix" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Percent character should be escaped with backslash", expected, buf.toString());
    }

    /**
     * Verifies that a right parenthesis character (')') is escaped.
     */
    @Test
    public void testEscapeRightParenthesisCharacter() {
        AlmostAsIsEscapeUtil util = newUtil();
        StringBuffer buf = new StringBuffer("data");
        char next = CoreConstants.RIGHT_PARENTHESIS_CHAR; // ')'
        int pointer = buf.length();

        util.escape("ignored", buf, next, pointer);

        String expected = "data" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals("Right parenthesis should be escaped with backslash", expected, buf.toString());
    }

    /**
     * Characters other than '%' and ')' must **not** be escaped.
     */
    @Test
    public void testEscapeOtherCharactersAreUnchanged() {
        AlmostAsIsEscapeUtil util = newUtil();
        char[] nonEscapable = {
                CoreConstants.LEFT_PARENTHESIS_CHAR, // '('
                CoreConstants.CURLY_LEFT,            // '{'
                CoreConstants.CURLY_RIGHT,           // '}'
                CoreConstants.DOT,                   // '.'
                CoreConstants.COMMA_CHAR,            // ','
                CoreConstants.DOLLAR,                // '$'
                'a', 'Z', '1', ' '
        };

        for (char ch : nonEscapable) {
            StringBuffer buf = new StringBuffer("base");
            int pointer = buf.length();
            util.escape("doesNotMatter", buf, ch, pointer);
            // No escaping should happen, buffer should simply contain the original text
            assertEquals("Character '" + ch + "' should not be escaped", "base", buf.toString());
        }
    }

    /**
     * Successive calls must escape each eligible character independently.
     */
    @Test
    public void testMultipleEscapesInSequence() {
        AlmostAsIsEscapeUtil util = newUtil();
        StringBuffer buf = new StringBuffer();

        // Simulate processing the string "%)a%(" character by character
        char[] input = {
                CoreConstants.PERCENT_CHAR,
                CoreConstants.RIGHT_PARENTHESIS_CHAR,
                'a',
                CoreConstants.PERCENT_CHAR,
                CoreConstants.LEFT_PARENTHESIS_CHAR
        };

        for (int i = 0; i < input.length; i++) {
            util.escape("ignored", buf, input[i], buf.length());
        }

        // Expected: escaped % , escaped ) , 'a' unchanged , escaped % , '(' unchanged
        String expected = new StringBuilder()
                .append(CoreConstants.ESCAPE_CHAR).append(CoreConstants.PERCENT_CHAR)
                .append(CoreConstants.ESCAPE_CHAR).append(CoreConstants.RIGHT_PARENTHESIS_CHAR)
                .append('a')
                .append(CoreConstants.ESCAPE_CHAR).append(CoreConstants.PERCENT_CHAR)
                .append(CoreConstants.LEFT_PARENTHESIS_CHAR)
                .toString();

        assertEquals("Sequential escaping should handle each character correctly", expected, buf.toString());
    }

    /**
     * The first argument (the user supplied escape character list) is ignored.
     * Supplying a list that does *not* contain '%' or ')' must still result in
     * those characters being escaped.
     */
    @Test
    public void testUserSuppliedEscapeCharsAreIgnored() {
        AlmostAsIsEscapeUtil util = newUtil();
        StringBuffer buf = new StringBuffer("test");
        char next = CoreConstants.PERCENT_CHAR;
        int pointer = buf.length();

        // Pass a completely unrelated escape list
        util.escape("XYZ", buf, next, pointer);

        String expected = "test" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("User supplied escape list must be ignored; percent still escaped", expected, buf.toString());
    }

    /**
     * Passing a {@code null} buffer should result in a {@link NullPointerException}
     * because {@link RestrictedEscapeUtil#escape} expects a non‑null {@link StringBuffer}.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsNPE() {
        AlmostAsIsEscapeUtil util = newUtil();
        util.escape("any", null, CoreConstants.PERCENT_CHAR, 0);
    }

    /**
     * Verify that the class implements {@link IEscapeUtil}.
     */
    @Test
    public void testImplementsIEscapeUtil() {
        AlmostAsIsEscapeUtil util = newUtil();
        assertTrue("AlmostAsIsEscapeUtil should implement IEscapeUtil", util instanceof IEscapeUtil);
    }
}

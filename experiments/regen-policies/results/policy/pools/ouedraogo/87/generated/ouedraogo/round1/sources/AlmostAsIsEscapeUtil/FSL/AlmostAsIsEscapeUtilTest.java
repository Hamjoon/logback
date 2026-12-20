package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil createUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * Verify that a percent sign is escaped (prefixed with the escape character).
     */
    @Test
    public void escape_percentIsEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("ignoredEscapeChars", buf, CoreConstants.PERCENT_CHAR, 0);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Percent should be escaped with the escape character", expected, buf.toString());
    }

    /**
     * Verify that a right parenthesis is escaped.
     */
    @Test
    public void escape_rightParenthesisIsEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("doesNotMatter", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 123);

        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals("Right parenthesis should be escaped", expected, buf.toString());
    }

    /**
     * Characters that are *not* in the allowed escape set must be left untouched.
     */
    @Test
    public void escape_otherCharactersAreNotEscaped() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        char[] notEscaped = {
                CoreConstants.LEFT_PARENTHESIS_CHAR,
                CoreConstants.CURLY_LEFT,
                CoreConstants.CURLY_RIGHT,
                'a',
                'Z',
                '1',
                CoreConstants.DASH_CHAR,
                CoreConstants.DOT,
                CoreConstants.COLON_CHAR
        };

        for (char ch : notEscaped) {
            buf.setLength(0); // reset buffer
            util.escape("any", buf, ch, 0);
            assertEquals("Character '" + ch + "' should not be escaped", String.valueOf(ch), buf.toString());
        }
    }

    /**
     * The method must honour the existing contents of the buffer – it should
     * simply append the escaped (or not‑escaped) character.
     */
    @Test
    public void escape_appendsToExistingBuffer() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("prefix-");

        // Escape a percent sign
        util.escape("", buf, CoreConstants.PERCENT_CHAR, 0);
        // Append a normal character
        util.escape("", buf, 'X', 0);
        // Escape a right parenthesis
        util.escape("", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);

        String expected = "prefix-" +
                CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR +
                "X" +
                CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;

        assertEquals("Buffer should contain the original content plus escaped characters", expected, buf.toString());
    }

    /**
     * The first argument (additionalEscapeChars) is ignored by the overridden
     * implementation – the set of characters to escape is always "%)".
     */
    @Test
    public void escape_ignoresProvidedEscapeCharsArgument() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Pass a bogus escapeChars string that does NOT contain '%' or ')'
        util.escape("xyz", buf, CoreConstants.PERCENT_CHAR, 0);
        String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
        assertEquals("Even with a bogus escapeChars argument, '%' must be escaped", expected, buf.toString());

        // Now pass a string that *does* contain '%' – it still should not affect the result
        buf.setLength(0);
        util.escape("%", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;
        assertEquals("Even when escapeChars contains '%', only ')' is escaped", expected, buf.toString());
    }

    /**
     * Different pointer values must not change the escaping behaviour.
     */
    @Test
    public void escape_pointerHasNoEffectOnResult() {
        AlmostAsIsEscapeUtil util = createUtil();

        for (int pointer : new int[]{-1, 0, 1, 42, Integer.MAX_VALUE}) {
            StringBuffer buf = new StringBuffer();
            util.escape("", buf, CoreConstants.PERCENT_CHAR, pointer);
            String expected = "" + CoreConstants.ESCAPE_CHAR + CoreConstants.PERCENT_CHAR;
            assertEquals("Pointer value " + pointer + " should not affect escaping of '%'", expected, buf.toString());
        }
    }
}

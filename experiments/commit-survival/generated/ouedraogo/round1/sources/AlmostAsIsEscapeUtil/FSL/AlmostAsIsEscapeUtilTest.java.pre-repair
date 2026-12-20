package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that invokes {@link AlmostAsIsEscapeUtil#escape(String, StringBuffer, char, int)}
     * and returns the resulting buffer content as a String.
     */
    private String escapeWithUtil(AlmostAsIsEscapeUtil util, String initial, char next, int pointer) {
        StringBuffer buf = new StringBuffer(initial);
        // The first argument (escapeChars) is ignored by the implementation,
        // but we pass a non‑null value to satisfy the signature.
        util.escape("ignored", buf, next, pointer);
        return buf.toString();
    }

    @Test
    public void testEscapePercentCharacter_isEscaped() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        String result = escapeWithUtil(util, "", CoreConstants.PERCENT_CHAR, 0);
        // Expected: a backslash followed by the percent sign.
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, result);
    }

    @Test
    public void testEscapeRightParenthesis_isEscaped() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        String result = escapeWithUtil(util, "", CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        // Expected: a backslash followed by the right parenthesis.
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, result);
    }

    @Test
    public void testEscapeOtherCharacter_isNotEscaped() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        char nonEscaped = 'A';
        String result = escapeWithUtil(util, "", nonEscaped, 0);
        // No escaping should happen; the buffer should contain just the character.
        assertEquals(String.valueOf(nonEscaped), result);
    }

    @Test
    public void testEscapeSequenceMixedCharacters() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        StringBuilder sb = new StringBuilder();
        StringBuffer buf = new StringBuffer();

        // Build a mixed sequence: a % b ) c
        char[] chars = {'a', CoreConstants.PERCENT_CHAR, 'b', CoreConstants.RIGHT_PARENTHESIS_CHAR, 'c'};
        for (int i = 0; i < chars.length; i++) {
            util.escape("ignored", buf, chars[i], i);
        }

        // Expected: a \% b \) c
        String expected = "a\\" + CoreConstants.PERCENT_CHAR + "b\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR + "c";
        assertEquals(expected, buf.toString());
    }

    @Test
    public void testEscapeIgnoresProvidedEscapeCharsArgument() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // Pass a custom escapeChars string that contains characters we do NOT want to be escaped.
        String customEscapeChars = "@#";
        StringBuffer buf = new StringBuffer();

        // Try to escape '@' – it should NOT be escaped because the implementation
        // only cares about '%' and ')'.
        util.escape(customEscapeChars, buf, '@', 0);
        assertEquals("@", buf.toString());

        // Now escape '%' – it must still be escaped even though it is not in the custom list.
        util.escape(customEscapeChars, buf, CoreConstants.PERCENT_CHAR, 1);
        assertEquals("@\\" + CoreConstants.PERCENT_CHAR, buf.toString());
    }

    @Test
    public void testEscapeWithExistingBufferContent() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        StringBuffer buf = new StringBuffer("prefix-");
        // Escape a ')' after existing content.
        util.escape("ignored", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        assertEquals("prefix-\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, buf.toString());
    }

    @Test
    public void testEscapePointerParameterDoesNotAffectResult() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // Use two different pointer values for the same character.
        String result1 = escapeWithUtil(util, "", CoreConstants.PERCENT_CHAR, 5);
        String result2 = escapeWithUtil(util, "", CoreConstants.PERCENT_CHAR, 99);

        // Both results must be identical.
        assertEquals(result1, result2);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, result1);
    }
}

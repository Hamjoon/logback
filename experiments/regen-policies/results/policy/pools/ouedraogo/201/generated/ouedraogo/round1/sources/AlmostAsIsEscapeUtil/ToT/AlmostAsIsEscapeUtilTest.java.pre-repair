package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that invokes {@link AlmostAsIsEscapeUtil#escape(String, StringBuffer, char, int)}
     * and returns the resulting buffer content.
     */
    private String invokeEscape(char nextChar, int pointer, String ignoredEscapeChars) {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape(ignoredEscapeChars, buf, nextChar, pointer);
        return buf.toString();
    }

    @Test
    public void escape_percentCharacter_isEscaped() {
        // '%' is one of the two characters that must be escaped by this util
        String result = invokeEscape('%', 0, "XYZ"); // the supplied escapeChars should be ignored
        assertEquals("" + CoreConstants.ESCAPE_CHAR + '%', result);
    }

    @Test
    public void escape_rightParenthesis_isEscaped() {
        // ')' (RIGHT_PARENTHESIS_CHAR) must be escaped as well
        String result = invokeEscape(CoreConstants.RIGHT_PARENTHESIS_CHAR, 0, null);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR, result);
    }

    @Test
    public void escape_otherCharacters_areNotEscaped() {
        // Characters other than '%' and ')' should be written unchanged
        char[] others = {'a', '1', '-', CoreConstants.LEFT_PARENTHESIS_CHAR, CoreConstants.CURLY_LEFT,
                        CoreConstants.CURLY_RIGHT, CoreConstants.DOLLAR, CoreConstants.DOT};

        for (char c : others) {
            String result = invokeEscape(c, 0, "any");
            assertEquals("Character '" + c + "' should not be escaped", String.valueOf(c), result);
        }
    }

    @Test
    public void escape_multipleCalls_accumulatesCorrectly() {
        // Verify that successive calls correctly concatenate escaped and non‑escaped characters
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // sequence: normal, percent, normal, right parenthesis, normal
        util.escape("", buf, 'x', 0);                 // x
        util.escape("", buf, '%', 1);                 // \%
        util.escape("", buf, 'y', 2);                 // y
        util.escape("", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 3); // \)
        util.escape("", buf, 'z', 4);                 // z

        String expected = "x" + CoreConstants.ESCAPE_CHAR + '%' + "y"
                + CoreConstants.ESCAPE_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR + "z";

        assertEquals(expected, buf.toString());
    }

    @Test
    public void escape_ignoresSuppliedEscapeCharsParameter() {
        // The first argument is deliberately wrong; the util must still escape only % and )
        String resultPercent = invokeEscape('%', 0, "abc%def");
        String resultParen   = invokeEscape(')', 0, "abc)def");
        String resultOther   = invokeEscape('b', 0, "%)"); // even though % and ) are supplied, 'b' must stay unchanged

        assertEquals("" + CoreConstants.ESCAPE_CHAR + '%', resultPercent);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + ')', resultParen);
        assertEquals("b", resultOther);
    }

    @Test
    public void escape_withNonZeroPointer_doesNotAffectResult() {
        // The pointer argument is not used by this implementation; any value should behave the same
        String result1 = invokeEscape('%', 10, null);
        String result2 = invokeEscape('%', 999, null);
        assertEquals(result1, result2);
        assertEquals("" + CoreConstants.ESCAPE_CHAR + '%', result1);
    }

    @Test
    public void escape_nullNextChar_isHandledGracefully() {
        // Although the contract expects a char, we simulate the edge case where the caller passes the
        // null character (char value 0). The util should treat it as a normal character and NOT escape it.
        String result = invokeEscape('\0', 0, null);
        assertEquals(String.valueOf('\0'), result);
    }
}

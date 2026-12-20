package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that invokes {@link AlmostAsIsEscapeUtil#escape(String, StringBuffer, char, int)}
     * with a fresh buffer and returns the resulting string.
     */
    private String escapeChar(char next) {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // The first argument (escapeChars) is ignored by the implementation,
        // but we pass an empty string for completeness.
        util.escape("", buf, next, 0);
        return buf.toString();
    }

    @Test
    public void shouldEscapePercentCharacter() {
        // According to the contract the only characters that must be escaped are
        // '%' and ')'. The default escaping in RestrictedEscapeUtil prefixes the
        // character with the escape character (CoreConstants.ESCAPE_CHAR, i.e. '\\').
        String result = escapeChar(CoreConstants.PERCENT_CHAR);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, result);
    }

    @Test
    public void shouldEscapeRightParenthesisCharacter() {
        String result = escapeChar(CoreConstants.RIGHT_PARENTHESIS_CHAR);
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, result);
    }

    @Test
    public void shouldNotEscapeOtherCharacters() {
        char[] nonEscaped = {
                CoreConstants.LEFT_PARENTHESIS_CHAR,
                CoreConstants.CURLY_LEFT,
                CoreConstants.CURLY_RIGHT,
                CoreConstants.COMMA_CHAR,
                CoreConstants.DOUBLE_QUOTE_CHAR,
                CoreConstants.SINGLE_QUOTE_CHAR,
                CoreConstants.COLON_CHAR,
                CoreConstants.DASH_CHAR,
                CoreConstants.EQUALS_CHAR,
                CoreConstants.DOT,
                CoreConstants.TAB,
                CoreConstants.DOLLAR,
                'a', 'Z', '0', '9', ' '
        };
        for (char ch : nonEscaped) {
            String result = escapeChar(ch);
            assertEquals(String.valueOf(ch), result);
        }
    }

    @Test
    public void shouldAppendEscapedAndNonEscapedCharactersInSequence() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Simulate processing the string "%a)bc%". After each character we call escape.
        char[] sequence = {
                CoreConstants.PERCENT_CHAR, // escaped
                'a',                         // unchanged
                CoreConstants.RIGHT_PARENTHESIS_CHAR, // escaped
                'b', 'c',                    // unchanged
                CoreConstants.PERCENT_CHAR  // escaped
        };
        for (int i = 0; i < sequence.length; i++) {
            util.escape("", buf, sequence[i], i);
        }

        // Expected: \%a\)bc\%
        String expected = "\\" + CoreConstants.PERCENT_CHAR
                + "a"
                + "\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR
                + "bc"
                + "\\" + CoreConstants.PERCENT_CHAR;
        assertEquals(expected, buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void shouldThrowNPEWhenBufferIsNull() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        // Passing null buffer should result in NPE (StringBuffer methods are invoked internally)
        util.escape("", null, CoreConstants.PERCENT_CHAR, 0);
    }

    @Test
    public void escapeMethodIgnoresProvidedEscapeCharsArgument() {
        // The first argument is deliberately set to a string that does NOT contain
        // the characters we expect to be escaped. The implementation should ignore it
        // and still escape '%' and ')'.
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("XYZ", buf, CoreConstants.PERCENT_CHAR, 0);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, buf.toString());

        buf.setLength(0);
        util.escape("XYZ", buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, buf.toString());
    }
}

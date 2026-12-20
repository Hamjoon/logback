package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscapePercent() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Percent character must be escaped
        StringBuffer sb = new StringBuffer();
        // pattern must contain the character at the supplied index
        util.escape("%", sb, CoreConstants.PERCENT_CHAR, 0);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, sb.toString());
    }

    @Test
    public void testEscapeRightParenthesis() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 2. Right parenthesis must be escaped
        StringBuffer sb = new StringBuffer();
        util.escape(")", sb, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, sb.toString());
    }

    @Test
    public void testNoEscapeForOtherCharacters() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 3. Characters other than '%' and ')' must NOT be escaped
        StringBuffer sb = new StringBuffer();
        util.escape("a", sb, 'a', 0);
        assertEquals("a", sb.toString());
    }

    @Test
    public void testEscapeCharsArgumentIsIgnored() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 4. Verify that the supplied escapeChars argument is truly ignored
        StringBuffer sb = new StringBuffer();
        // The percent sign is at index 3 in the pattern "xyz%)"
        util.escape("xyz%)", sb, CoreConstants.PERCENT_CHAR, 3);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, sb.toString());
    }
}

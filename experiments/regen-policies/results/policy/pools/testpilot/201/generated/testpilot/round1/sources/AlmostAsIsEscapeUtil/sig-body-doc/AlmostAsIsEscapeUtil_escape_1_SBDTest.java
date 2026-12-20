package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Percent character must be escaped
        StringBuffer sb = new StringBuffer();
        util.escape("any", sb, CoreConstants.PERCENT_CHAR, 0);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, sb.toString());

        // 2. Right parenthesis must be escaped
        sb.setLength(0);
        util.escape("ignored", sb, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, sb.toString());

        // 3. Characters other than '%' and ')' must NOT be escaped
        sb.setLength(0);
        util.escape("doesn't matter", sb, 'a', 0);
        assertEquals("a", sb.toString());

        // 4. Verify that the supplied escapeChars argument is truly ignored
        sb.setLength(0);
        util.escape("xyz%)", sb, CoreConstants.PERCENT_CHAR, 0);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, sb.toString());
    }
}

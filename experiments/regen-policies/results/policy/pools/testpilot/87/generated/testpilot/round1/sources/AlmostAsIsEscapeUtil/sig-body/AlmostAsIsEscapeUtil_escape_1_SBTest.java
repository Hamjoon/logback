package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Percent character should be escaped (preceded by a back‑slash)
        StringBuffer sbPercent = new StringBuffer();
        util.escape("ignoredEscapeChars", sbPercent, CoreConstants.PERCENT_CHAR, 0);
        assertEquals("\\" + CoreConstants.PERCENT_CHAR, sbPercent.toString());

        // 2. Right parenthesis should be escaped (preceded by a back‑slash)
        StringBuffer sbRParen = new StringBuffer();
        util.escape("ignoredEscapeChars", sbRParen, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        assertEquals("\\" + CoreConstants.RIGHT_PARENTHESIS_CHAR, sbRParen.toString());

        // 3. A character that is not in the default escape set should be left unchanged
        StringBuffer sbOther = new StringBuffer();
        util.escape("ignoredEscapeChars", sbOther, 'a', 0);
        assertEquals("a", sbOther.toString());
    }
}

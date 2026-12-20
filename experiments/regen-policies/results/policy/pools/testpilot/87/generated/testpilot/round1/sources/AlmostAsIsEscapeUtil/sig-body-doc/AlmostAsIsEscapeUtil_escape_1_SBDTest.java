package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Percent sign should be escaped regardless of the supplied escapeChars argument
        StringBuffer sbPercent = new StringBuffer("pre");
        util.escape("xyz", sbPercent, '%', 0);
        assertEquals("pre\\%", sbPercent.toString());

        // 2. Right parenthesis should be escaped
        StringBuffer sbRParen = new StringBuffer();
        util.escape("", sbRParen, ')', 10);
        assertEquals("\\)", sbRParen.toString());

        // 3. A character that is not '%' or ')' should be appended unchanged
        StringBuffer sbOther = new StringBuffer();
        util.escape(null, sbOther, 'a', 0);
        assertEquals("a", sbOther.toString());

        // 4. Verify that the method ignores the escapeChars parameter completely
        StringBuffer sbIgnore = new StringBuffer();
        util.escape("only-this-should-be-ignored", sbIgnore, '%', 5);
        assertEquals("\\%", sbIgnore.toString());
    }
}

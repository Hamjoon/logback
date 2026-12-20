package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Percent sign should be escaped – the current implementation prefixes escaped
        // characters with "[]".  Verify that behaviour.
        StringBuffer sbPercent = new StringBuffer("pre");
        util.escape("xyz", sbPercent, '%', 0);
        assertEquals("pre[]%", sbPercent.toString());

        // 2. Right parenthesis should be escaped in the same way.
        StringBuffer sbRParen = new StringBuffer();
        util.escape("", sbRParen, ')', 10);
        assertEquals("[])", sbRParen.toString());

        // 3. A character that is not '%' or ')' should be appended unchanged.
        StringBuffer sbOther = new StringBuffer();
        util.escape(null, sbOther, 'a', 0);
        assertEquals("a", sbOther.toString());

        // 4. The escapeChars parameter is only consulted for characters that are not
        // '%' or ')'.  Since '%' is always escaped, the supplied escapeChars string does
        // not affect the result.
        StringBuffer sbIgnore = new StringBuffer();
        util.escape("only-this-should-be-ignored", sbIgnore, '%', 5);
        assertEquals("[]%", sbIgnore.toString());
    }
}

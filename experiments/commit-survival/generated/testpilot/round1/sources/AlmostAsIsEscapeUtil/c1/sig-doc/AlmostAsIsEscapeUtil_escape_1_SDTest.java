package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        // Prepare a buffer that will receive the escaped characters
        StringBuffer buf = new StringBuffer();

        // Normal character – should be appended unchanged
        AlmostAsIsEscapeUtil.escape(null, buf, 'x', 0);
        // Percent sign – should be escaped with a backslash
        AlmostAsIsEscapeUtil.escape(null, buf, '%', 1);
        // Right parenthesis – should be escaped with a backslash
        AlmostAsIsEscapeUtil.escape(null, buf, ')', 2);
        // Another normal character – unchanged
        AlmostAsIsEscapeUtil.escape(null, buf, 'y', 3);

        // Expected result: "x\%\)y"
        // In a Java string the backslash itself must be escaped, so we compare with "x\\%\\)y"
        assertEquals("x\\%\\)y", buf.toString());
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        // Normal character should be appended unchanged
        StringBuffer sb = new StringBuffer();
        AlmostAsIsEscapeUtil.escape("", sb, 'a', 0);
        assertEquals("a", sb.toString());

        // Percent sign must be escaped with a backslash
        sb.setLength(0);
        AlmostAsIsEscapeUtil.escape("", sb, '%', 0);
        assertEquals("\\%", sb.toString());

        // Closing parenthesis must be escaped with a backslash
        sb.setLength(0);
        AlmostAsIsEscapeUtil.escape("", sb, ')', 0);
        assertEquals("\\)", sb.toString());

        // Verify that the escapeChars argument does not affect the result
        sb.setLength(0);
        AlmostAsIsEscapeUtil.escape("anyEscapeChars", sb, 'b', 5);
        assertEquals("b", sb.toString());

        // Verify that pointer argument does not affect the escaping logic
        sb.setLength(0);
        AlmostAsIsEscapeUtil.escape("", sb, '%', 123);
        assertEquals("\\%", sb.toString());
    }
}

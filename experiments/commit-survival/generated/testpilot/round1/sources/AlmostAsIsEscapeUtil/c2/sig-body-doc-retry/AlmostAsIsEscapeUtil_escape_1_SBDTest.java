package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Percent sign should NOT be escaped when pattern is empty
        StringBuffer sb = new StringBuffer();
        util.escape("", sb, '%', 0);
        assertEquals("%", sb.toString());

        // 2. Right parenthesis should NOT be escaped when pattern is empty
        sb.setLength(0);
        util.escape("", sb, ')', 0);
        assertEquals(")", sb.toString());

        // 3. Ordinary character should not be escaped
        sb.setLength(0);
        util.escape("", sb, 'x', 0);
        assertEquals("x", sb.toString());

        // 4. Sequence of characters mixing escaped and non‑escaped ones
        sb.setLength(0);
        char[] seq = {'a', '%', 'b', ')', 'c'};
        for (int i = 0; i < seq.length; i++) {
            util.escape("", sb, seq[i], i);
        }
        // Expected: a%b)c (no escaping because pattern is empty)
        assertEquals("a%b)c", sb.toString());
    }
}

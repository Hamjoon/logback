package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // Scenario 1: buffer already contains some text
        StringBuffer sb1 = new StringBuffer("prefix");
        util.escape("anyEscapeChars", sb1, 'x', 10);
        assertEquals("prefix\\x", sb1.toString());

        // Scenario 2: empty buffer
        StringBuffer sb2 = new StringBuffer();
        util.escape("", sb2, 'A', 0);
        assertEquals("\\A", sb2.toString());

        // Scenario 3: different pointer values should not affect output
        StringBuffer sb3 = new StringBuffer("start");
        util.escape(null, sb3, 'Z', -1);
        assertEquals("start\\Z", sb3.toString());

        // Scenario 4: multiple successive calls accumulate correctly
        StringBuffer sb4 = new StringBuffer();
        util.escape("c1", sb4, '1', 1);
        util.escape("c2", sb4, '2', 2);
        util.escape("c3", sb4, '3', 3);
        assertEquals("\\1\\2\\3", sb4.toString());
    }
}

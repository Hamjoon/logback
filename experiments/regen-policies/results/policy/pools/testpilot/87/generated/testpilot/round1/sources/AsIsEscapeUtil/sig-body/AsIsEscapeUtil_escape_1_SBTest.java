package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // Scenario 1: normal escape with non‑empty escapeChars
        StringBuffer sb1 = new StringBuffer("pre");
        util.escape("abc", sb1, 'X', 10);
        assertEquals("pre\\X", sb1.toString());

        // Scenario 2: empty escapeChars should behave the same (they are ignored)
        StringBuffer sb2 = new StringBuffer();
        util.escape("", sb2, 'y', 0);
        assertEquals("\\y", sb2.toString());

        // Scenario 3: null escapeChars – method does not use the argument, so it should still work
        StringBuffer sb3 = new StringBuffer("start");
        util.escape(null, sb3, 'Z', -1);
        assertEquals("start\\Z", sb3.toString());

        // Scenario 4: verify that the pointer argument does not affect the output
        StringBuffer sb4 = new StringBuffer();
        util.escape("any", sb4, 'a', 12345);
        assertEquals("\\a", sb4.toString());
        util.escape("any", sb4, 'b', -999);
        assertEquals("\\a\\b", sb4.toString());
    }
}

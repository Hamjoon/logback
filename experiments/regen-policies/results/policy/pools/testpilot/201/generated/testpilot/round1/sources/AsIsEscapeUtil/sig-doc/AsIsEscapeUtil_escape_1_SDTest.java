package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // 1. Normal case – a character is appended unchanged.
        StringBuffer sb1 = new StringBuffer("prefix");
        util.escape("abc", sb1, 'X', 0);
        assertEquals("prefixX", sb1.toString());

        // 2. Empty escapeChars – still appends the character unchanged.
        StringBuffer sb2 = new StringBuffer("start");
        util.escape("", sb2, '\\', 5);
        assertEquals("start\\", sb2.toString());

        // 3. Null escapeChars – method should behave the same (no NPE, just append).
        StringBuffer sb3 = new StringBuffer();
        util.escape(null, sb3, 'Z', 10);
        assertEquals("Z", sb3.toString());

        // 4. Multiple sequential calls – buffer grows correctly.
        util.escape("any", sb3, 'Y', 1);
        util.escape("any", sb3, 'W', 2);
        assertEquals("ZYW", sb3.toString());
    }
}

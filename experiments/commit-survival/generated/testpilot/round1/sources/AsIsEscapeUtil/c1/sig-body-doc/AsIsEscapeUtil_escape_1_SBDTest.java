package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // 1. Normal character – the method should prepend a backslash.
        StringBuffer sb1 = new StringBuffer("pre");
        util.escape("ignored", sb1, 'A', 0);
        assertEquals("pre\\A", sb1.toString());

        // 2. The next character itself is a backslash – it should be escaped as "\\".
        StringBuffer sb2 = new StringBuffer();
        util.escape(null, sb2, '\\', 10);
        assertEquals("\\\\", sb2.toString());

        // 3. Unicode character – still just a backslash plus the character.
        StringBuffer sb3 = new StringBuffer();
        util.escape("", sb3, '\u2603', -1); // snowman
        assertEquals("\\\u2603", sb3.toString());

        // 4. Verify that escapeChars and pointer arguments are ignored.
        StringBuffer sb4 = new StringBuffer("start");
        util.escape("abc", sb4, 'Z', 999);
        assertEquals("start\\Z", sb4.toString());
    }
}

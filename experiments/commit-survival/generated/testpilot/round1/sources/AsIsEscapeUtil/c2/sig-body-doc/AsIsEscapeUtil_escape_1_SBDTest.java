package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // case 1: empty buffer, simple character
        StringBuffer sb1 = new StringBuffer();
        util.escape("ignored", sb1, 'a', 0);
        assertEquals("\\a", sb1.toString());

        // case 2: buffer already contains data, next char is a backslash
        StringBuffer sb2 = new StringBuffer("prefix");
        util.escape("alsoIgnored", sb2, '\\', 10);
        assertEquals("prefix\\\\", sb2.toString());

        // case 3: verify that the escapeChars and pointer arguments are truly ignored
        StringBuffer sb3 = new StringBuffer();
        util.escape("!@#$%^&*()", sb3, 'Z', 12345);
        assertEquals("\\Z", sb3.toString());
    }
}

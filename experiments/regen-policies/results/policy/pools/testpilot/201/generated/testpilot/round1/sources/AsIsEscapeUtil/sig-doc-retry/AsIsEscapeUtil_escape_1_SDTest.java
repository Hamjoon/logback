package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // 1. Normal case – a character is escaped (a backslash is prefixed) regardless of escapeChars.
        StringBuffer sb1 = new StringBuffer("prefix");
        util.escape("abc", sb1, 'X', 0);
        assertEquals("prefix\\X", sb1.toString());

        // 2. Empty escapeChars – still escapes the character (adds a backslash before it).
        StringBuffer sb2 = new StringBuffer("start");
        util.escape("", sb2, '\\', 5);
        // The original character is a backslash, so after escaping we get two backslashes.
        assertEquals("start\\\\", sb2.toString());

        // 3. Null escapeChars – method should behave the same (no NPE, just escape the character).
        StringBuffer sb3 = new StringBuffer();
        util.escape(null, sb3, 'Z', 10);
        assertEquals("\\Z", sb3.toString());

        // 4. Multiple sequential calls – buffer grows correctly with each escaped character.
        util.escape("any", sb3, 'Y', 1);
        util.escape("any", sb3, 'W', 2);
        assertEquals("\\Z\\Y\\W", sb3.toString());
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SDTest {

    @Test
    public void testEscape() {
        // 1. Basic usage – the next character is simply appended.
        StringBuffer sb1 = new StringBuffer("abc");
        AsIsEscapeUtil.escape("xyz", sb1, 'd', 0);
        assertEquals("abcd", sb1.toString());

        // 2. Empty escapeChars – still just appends the character.
        StringBuffer sb2 = new StringBuffer("");
        AsIsEscapeUtil.escape("", sb2, 'e', 10);
        assertEquals("e", sb2.toString());

        // 3. Multiple successive calls – each call appends its own character.
        StringBuffer sb3 = new StringBuffer("start");
        AsIsEscapeUtil.escape("any", sb3, '-', 1);
        AsIsEscapeUtil.escape("any", sb3, '1', 2);
        AsIsEscapeUtil.escape("any", sb3, '2', 3);
        AsIsEscapeUtil.escape("any", sb3, '3', 4);
        assertEquals("start-123", sb3.toString());

        // 4. Verify that the pointer argument does not affect the result.
        StringBuffer sb4 = new StringBuffer("ptr");
        AsIsEscapeUtil.escape("ignore", sb4, 'X', 999);
        assertEquals("ptrX", sb4.toString());

        // 5. Verify that a null escapeChars argument does not cause a NPE and behaves like an empty string.
        StringBuffer sb5 = new StringBuffer("null");
        AsIsEscapeUtil.escape(null, sb5, 'Y', 0);
        assertEquals("nullY", sb5.toString());
    }
}

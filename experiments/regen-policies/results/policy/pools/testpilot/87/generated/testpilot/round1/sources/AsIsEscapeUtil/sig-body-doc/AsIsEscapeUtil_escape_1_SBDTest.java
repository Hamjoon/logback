package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // First scenario: buffer already contains some text, non‑empty escapeChars, positive pointer
        StringBuffer sb1 = new StringBuffer("prefix");
        char next1 = 'x';
        util.escape("anyEscapeChars", sb1, next1, 10);
        assertEquals("prefix\\x", sb1.toString());

        // Second scenario: empty buffer, empty escapeChars, negative pointer
        StringBuffer sb2 = new StringBuffer();
        char next2 = 'A';
        util.escape("", sb2, next2, -1);
        assertEquals("\\A", sb2.toString());

        // Third scenario: buffer with Unicode characters, null escapeChars (should be tolerated)
        StringBuffer sb3 = new StringBuffer("\u2603"); // snowman
        char next3 = '\u00E9'; // é
        util.escape(null, sb3, next3, 0);
        assertEquals("\u2603\\\u00E9", sb3.toString());
    }
}

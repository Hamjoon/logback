package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_escape_3_STest {

    @Test
    public void testEscape() {
        // 1. Normal escaping: each character present in escapeChars should be prefixed with a backslash.
        StringBuffer sb1 = new StringBuffer("a{b}c");
        new OptionTokenizer().escape("{}" , sb1);
        assertEquals("a\\{b\\}c", sb1.toString());

        // 2. No characters to escape: the buffer should remain unchanged.
        StringBuffer sb2 = new StringBuffer("xyz");
        new OptionTokenizer().escape("{}" , sb2);
        assertEquals("xyz", sb2.toString());

        // 3. Null escapeChars argument: the method should be a no‑op.
        StringBuffer sb3 = new StringBuffer("a{b}");
        new OptionTokenizer().escape(null, sb3);
        assertEquals("a{b}", sb3.toString());
    }
}

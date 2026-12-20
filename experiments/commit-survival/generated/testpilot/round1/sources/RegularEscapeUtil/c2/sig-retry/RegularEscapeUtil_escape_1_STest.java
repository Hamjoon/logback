package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link RegularEscapeUtil#escape(String, StringBuffer, char, int)}.
 */
public class RegularEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Characters that should be escaped
        String escapeChars = "*+?";

        // Create an instance of RegularEscapeUtil (the method is non‑static)
        RegularEscapeUtil util = new RegularEscapeUtil();

        // 1. Escape a character that is in the escape set
        StringBuffer buf1 = new StringBuffer();
        util.escape(escapeChars, buf1, '*', 0);
        assertEquals("\\*", buf1.toString());

        // 2. Do not escape a character that is NOT in the escape set
        StringBuffer buf2 = new StringBuffer();
        util.escape(escapeChars, buf2, 'a', 0);
        assertEquals("a", buf2.toString());

        // 3. Multiple successive calls – mixed escaped and non‑escaped characters
        StringBuffer buf3 = new StringBuffer();
        util.escape(escapeChars, buf3, '+', 0); // should be escaped
        util.escape(escapeChars, buf3, 'b', 2); // should not be escaped
        util.escape(escapeChars, buf3, '?', 3); // should be escaped
        assertEquals("\\+b\\?", buf3.toString());

        // 4. Verify that the pointer argument does not affect the escaping logic
        // (use a large pointer value to ensure it is ignored)
        StringBuffer buf4 = new StringBuffer();
        util.escape(escapeChars, buf4, '*', 999);
        assertEquals("\\*", buf4.toString());
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Prepare a buffer and define the characters that must be escaped
        String escapeChars = "[]{}";
        StringBuffer buf = new StringBuffer();

        // Create an instance of the utility class (the method is non‑static)
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();

        // 1. Character that needs escaping – should be prefixed with a backslash
        util.escape(escapeChars, buf, '[', 0);
        assertEquals("\\[", buf.toString());

        // 2. Character that does NOT need escaping – should be appended as‑is
        util.escape(escapeChars, buf, 'x', 1);
        assertEquals("\\[x", buf.toString());

        // 3. Another escapable character – ensure multiple calls concatenate correctly
        util.escape(escapeChars, buf, '}', 2);
        assertEquals("\\[x\\}", buf.toString());

        // 4. Verify that characters not listed are left untouched even when they appear later
        util.escape(escapeChars, buf, 'Z', 3);
        assertEquals("\\[x\\}Z", buf.toString());
    }
}

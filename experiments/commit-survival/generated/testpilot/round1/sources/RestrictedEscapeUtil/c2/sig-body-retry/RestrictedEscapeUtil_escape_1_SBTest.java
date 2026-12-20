package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Prepare a buffer and define the set of characters that are allowed to be escaped directly
        StringBuffer buf = new StringBuffer();
        String escapeChars = "abc";

        // Create an instance of the utility class (the method is non‑static)
        RestrictedEscapeUtil util = new RestrictedEscapeUtil();

        // Case 1: the character to be processed is in the escape set -> it should be appended as‑is
        util.escape(escapeChars, buf, 'a', 0);
        assertEquals("a", buf.toString());

        // Case 2: the character is NOT in the escape set -> a backslash should be added before it
        util.escape(escapeChars, buf, 'x', 1);
        // Expected buffer content: previous 'a' plus "\x"
        assertEquals("a\\x", buf.toString());

        // Additional sanity check: another non‑escaped character
        util.escape(escapeChars, buf, 'z', 2);
        assertEquals("a\\x\\z", buf.toString());

        // And a character that is in the set again
        util.escape(escapeChars, buf, 'c', 3);
        assertEquals("a\\x\\zc", buf.toString());
    }
}

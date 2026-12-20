package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class RegularEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Create an instance of RegularEscapeUtil because the escape method is non‑static
        RegularEscapeUtil util = new RegularEscapeUtil();

        // 1. Directly escaped character (present in escapeChars)
        StringBuffer sb = new StringBuffer();
        util.escape("x", sb, 'x', 5);
        assertEquals("x", sb.toString());

        // 2. Underscore is swallowed
        sb.setLength(0);
        util.escape("", sb, '_', 10);
        assertEquals("", sb.toString());

        // 3. Backslash is emitted
        sb.setLength(0);
        util.escape("", sb, '\\', 1);
        assertEquals("\\", sb.toString());

        // 4. Tab character
        sb.setLength(0);
        util.escape("", sb, 't', 2);
        assertEquals("\t", sb.toString());

        // 5. Carriage return
        sb.setLength(0);
        util.escape("", sb, 'r', 3);
        assertEquals("\r", sb.toString());

        // 6. New line
        sb.setLength(0);
        util.escape("", sb, 'n', 4);
        assertEquals("\n", sb.toString());

        // 7. Illegal character – should throw IllegalArgumentException with proper message
        sb.setLength(0);
        try {
            util.escape("", sb, 'z', 7);
            fail("Expected IllegalArgumentException for illegal escape character");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertThat(msg, Matchers.containsString("Illegal char 'z"));
            assertThat(msg, Matchers.containsString("at column 7"));
            // default allowed chars are \\ and \_
            assertThat(msg, Matchers.containsString("\\\\"));
            assertThat(msg, Matchers.containsString("\\_"));
        }

        // 8. Illegal character with custom escapeChars – message should list those chars
        sb.setLength(0);
        try {
            util.escape("ab", sb, 'c', 12);
            fail("Expected IllegalArgumentException for illegal escape character with custom escapeChars");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // The message should mention the custom escape characters 'a' and 'b'
            assertThat(msg, Matchers.containsString("a"));
            assertThat(msg, Matchers.containsString("b"));
            assertThat(msg, Matchers.containsString("Illegal char 'c"));
            assertThat(msg, Matchers.containsString("at column 12"));
        }
    }
}

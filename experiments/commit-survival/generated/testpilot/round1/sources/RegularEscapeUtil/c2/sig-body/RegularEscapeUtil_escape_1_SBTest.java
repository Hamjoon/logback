package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class RegularEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // 1. Escape character that is explicitly allowed via escapeChars
        StringBuffer sb = new StringBuffer();
        RegularEscapeUtil.escape("x", sb, 'x', 1);
        assertEquals("x", sb.toString());

        // 2. Underscore is swallowed
        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, '_', 2);
        assertEquals("", sb.toString());

        // 3. Back‑slash is emitted
        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, '\\', 3);
        assertEquals("\\", sb.toString());

        // 4. Tab, newline and carriage‑return are translated
        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, 't', 4);
        assertEquals("\t", sb.toString());

        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, 'n', 5);
        assertEquals("\n", sb.toString());

        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, 'r', 6);
        assertEquals("\r", sb.toString());

        // 5. Illegal character triggers an exception with a helpful message
        sb.setLength(0);
        try {
            RegularEscapeUtil.escape("x", sb, 'z', 7);
            fail("Expected IllegalArgumentException for illegal escape character");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // verify that the message contains the key parts
            assertThat(msg, Matchers.containsString("Illegal char 'z' at column 7"));
            assertThat(msg, Matchers.containsString("Only \\\\, \\_"));
            // the custom escape character we supplied should appear in the message
            assertThat(msg, Matchers.containsString("x"));
        }
    }
}

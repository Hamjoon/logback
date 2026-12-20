package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class RegularEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // 1. escapeChars contains the character -> character is appended
        StringBuffer sb1 = new StringBuffer();
        RegularEscapeUtil.escape("x", sb1, 'x', 1);
        assertEquals("x", sb1.toString());

        // 2. '_' is swallowed (no change to buffer)
        StringBuffer sb2 = new StringBuffer("start");
        RegularEscapeUtil.escape("", sb2, '_', 2);
        assertEquals("start", sb2.toString());

        // 3. backslash is appended
        StringBuffer sb3 = new StringBuffer();
        RegularEscapeUtil.escape("", sb3, '\\', 3);
        assertEquals("\\", sb3.toString());

        // 4. tab character is appended
        StringBuffer sb4 = new StringBuffer();
        RegularEscapeUtil.escape("", sb4, 't', 4);
        assertEquals("\t", sb4.toString());

        // 5. carriage‑return character is appended
        StringBuffer sb5 = new StringBuffer();
        RegularEscapeUtil.escape("", sb5, 'r', 5);
        assertEquals("\r", sb5.toString());

        // 6. newline character is appended
        StringBuffer sb6 = new StringBuffer();
        RegularEscapeUtil.escape("", sb6, 'n', 6);
        assertEquals("\n", sb6.toString());

        // 7. illegal character causes IllegalArgumentException with proper message
        StringBuffer sb7 = new StringBuffer();
        try {
            RegularEscapeUtil.escape("", sb7, 'z', 7);
            fail("Expected IllegalArgumentException for illegal escape character");
        } catch (IllegalArgumentException e) {
            // verify that the message contains the expected details
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Illegal char 'z' at column 7"),
                            Matchers.containsString("Only \\\\, \\_")
                    ));
        }
    }
}

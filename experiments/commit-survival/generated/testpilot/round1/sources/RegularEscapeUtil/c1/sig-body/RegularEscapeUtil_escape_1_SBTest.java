package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class RegularEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // 1. Character that is explicitly allowed via escapeChars should be appended unchanged.
        StringBuffer sb = new StringBuffer();
        RegularEscapeUtil.escape("a", sb, 'a', 5);
        assertEquals("a", sb.toString());

        // 2. Underscore '_' is swallowed (no output).
        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, '_', 10);
        assertEquals("", sb.toString());

        // 3. Backslash '\\' should be appended as a backslash.
        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, '\\', 1);
        assertEquals("\\", sb.toString());

        // 4. Tab, newline and carriage‑return are translated to their control characters.
        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, 't', 2);
        assertEquals("\t", sb.toString());

        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, 'n', 3);
        assertEquals("\n", sb.toString());

        sb.setLength(0);
        RegularEscapeUtil.escape("", sb, 'r', 4);
        assertEquals("\r", sb.toString());

        // 5. Any other character should cause an IllegalArgumentException with a helpful message.
        sb.setLength(0);
        try {
            RegularEscapeUtil.escape("", sb, 'z', 7);
            fail("Expected IllegalArgumentException for illegal escape character");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the illegal character and its column.
            assertThat(e.getMessage(), Matchers.containsString("Illegal char 'z"));
            assertThat(e.getMessage(), Matchers.containsString("column 7"));
        }
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // Create an instance of the utility class because `escape` is non‑static.
        AlmostAsIsEscapeUtil util = new AlmostAsIsEscapeUtil();

        // 1. Characters listed in escapeChars must be prefixed with a back‑slash.
        StringBuffer sb = new StringBuffer();
        util.escape("%", sb, '%', 0);
        assertEquals("\\%", sb.toString());

        // 2. Characters not listed in escapeChars are appended unchanged.
        util.escape("%", sb, 'A', 1);
        assertEquals("\\%A", sb.toString());

        // 3. A back‑slash is always escaped, even when escapeChars is empty.
        StringBuffer sb2 = new StringBuffer();
        util.escape("", sb2, '\\', 0);
        assertEquals("\\\\", sb2.toString());
    }
}

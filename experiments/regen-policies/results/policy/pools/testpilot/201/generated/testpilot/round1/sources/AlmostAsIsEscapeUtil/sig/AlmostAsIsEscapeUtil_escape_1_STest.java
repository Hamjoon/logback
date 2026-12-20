package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AlmostAsIsEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // 1. Characters listed in escapeChars must be prefixed with a back‑slash.
        StringBuffer sb = new StringBuffer();
        AlmostAsIsEscapeUtil.escape("%", sb, '%', 0);
        assertEquals("\\%", sb.toString());

        // 2. Characters not listed in escapeChars are appended unchanged.
        AlmostAsIsEscapeUtil.escape("%", sb, 'A', 1);
        assertEquals("\\%A", sb.toString());

        // 3. A back‑slash is always escaped, even when escapeChars is empty.
        StringBuffer sb2 = new StringBuffer();
        AlmostAsIsEscapeUtil.escape("", sb2, '\\', 0);
        assertEquals("\\\\", sb2.toString());
    }
}

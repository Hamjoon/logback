package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_STest {

    @Test
    public void testBasicEscape() {
        // null input should return null
        assertNull(RegularEscapeUtil.basicEscape(null));

        // empty string should remain empty
        assertEquals("", RegularEscapeUtil.basicEscape(""));

        // string without regex meta‑characters should be unchanged
        String plain = "abc123";
        assertEquals(plain, RegularEscapeUtil.basicEscape(plain));

        // string containing all characters that need escaping
        String input = "a.b*c+?^$()[]{}|\\";
        String expected = "a\\.b\\*c\\+\\?\\^\\$\\(\\)\\[\\]\\{\\}\\|\\\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

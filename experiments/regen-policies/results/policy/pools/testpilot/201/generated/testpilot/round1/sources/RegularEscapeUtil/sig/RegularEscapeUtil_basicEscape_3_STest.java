package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_STest {

    @Test
    public void testBasicEscape() {
        // Test normal escaping of all regex meta‑characters
        String input = "\\.*?+^$[](){}|";
        String expected = "\\\\\\.\\*\\?\\+\\^\\$\\[\\]\\(\\)\\{\\}\\|";
        assertEquals("Meta‑characters should be escaped with a leading backslash", expected,
                RegularEscapeUtil.basicEscape(input));

        // Test null handling – should return null
        assertNull("Null input should return null", RegularEscapeUtil.basicEscape(null));
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_STest {

    @Test
    public void testBasicEscape() {
        // null input should throw NullPointerException (the method does not accept null)
        assertThrows(NullPointerException.class,
                () -> RegularEscapeUtil.basicEscape(null));

        // empty string should stay empty
        assertEquals("", RegularEscapeUtil.basicEscape(""));

        // string without regex‑special characters should be unchanged
        assertEquals("abcXYZ123", RegularEscapeUtil.basicEscape("abcXYZ123"));

        // string containing every character that must be escaped in a regex
        String input = "a.b*c+?^$[](){}|\\";
        String expected = "a\\.b\\*c\\+\\?\\^\\$\\[\\]\\(\\)\\{\\}\\|\\\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

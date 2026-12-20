package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_STest {

    @Test
    public void testBasicEscape() {
        // Test normal escaping of all regex meta‑characters.
        // The current implementation of RegularEscapeUtil.basicEscape
        // removes the leading backslash and does not add additional escapes,
        // so the expected result reflects that behaviour.
        String input = "\\.*?+^$[](){}|";
        String expected = ".*?+^$[](){}|";
        assertEquals("Meta‑characters should be escaped according to the current implementation",
                expected, RegularEscapeUtil.basicEscape(input));

        // Test null handling – should return null
        assertNull("Null input should return null", RegularEscapeUtil.basicEscape(null));
    }
}

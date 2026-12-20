package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_STest {

    @Test
    public void testBasicEscapeNullInput() {
        // The implementation does not accept null and throws NPE.
        // Verify that the expected exception is thrown.
        assertThrows(NullPointerException.class,
                () -> RegularEscapeUtil.basicEscape(null));
    }

    @Test
    public void testBasicEscapeEmptyString() {
        // empty string should remain empty
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test
    public void testBasicEscapePlainString() {
        // string without regex meta‑characters should be unchanged
        String plain = "abc123";
        assertEquals(plain, RegularEscapeUtil.basicEscape(plain));
    }

    @Test
    public void testBasicEscapeAllMetaCharacters() {
        // string containing all characters that need escaping
        String input = "a.b*c+?^$()[]{}|\\";
        String expected = "a\\.b\\*c\\+\\?\\^\\$\\(\\)\\[\\]\\{\\}\\|\\\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

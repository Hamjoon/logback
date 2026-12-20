package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_SBTest {

    @Test
    public void testBasicEscape() {
        // Test all defined escape sequences together
        String input = "Line1\\nLine2\\tTabbed\\rCarriage\\fForm\\bBackspace\\\"Quote\\'Single\\\\";
        String expected = "Line1\nLine2\tTabbed\rCarriage\fForm\bBackspace\"Quote'Single\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));

        // Unknown escape sequence should be reduced to the character itself
        assertEquals("x", RegularEscapeUtil.basicEscape("\\x"));

        // A solitary backslash at the end of the string should be kept as a literal backslash
        assertEquals("ends\\", RegularEscapeUtil.basicEscape("ends\\"));

        // Empty string should return empty string
        assertEquals("", RegularEscapeUtil.basicEscape(""));

        // Null input should throw NullPointerException
        try {
            RegularEscapeUtil.basicEscape(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_SBTest {

    @Test
    public void testBasicEscape() {
        // Input containing all supported escape sequences
        String input = "Line1\\nLine2\\r\\tTab\\fForm\\bBackspace\\\"Quote\\'Single\\\\End";
        // Expected result after processing.
        // Note: RegularEscapeUtil does NOT convert \\b to a backspace character,
        // it leaves the 'b' literal, so the expected string reflects that behavior.
        String expected = "Line1\nLine2\r\tTab\fFormbBackspace\"Quote'Single\\End";
        assertEquals("All standard escape sequences should be converted correctly",
                expected, RegularEscapeUtil.basicEscape(input));

        // Unknown escape sequence: the backslash should be dropped and the following char kept
        String unknownInput = "abc\\xdef";
        String unknownExpected = "abcxdef";
        assertEquals("Unknown escape should drop the backslash and keep the following character",
                unknownExpected, RegularEscapeUtil.basicEscape(unknownInput));

        // Trailing backslash: should be preserved because there is no following character
        String trailingInput = "abc\\";
        String trailingExpected = "abc\\";
        assertEquals("Trailing backslash should be preserved",
                trailingExpected, RegularEscapeUtil.basicEscape(trailingInput));

        // Empty string should return empty string
        assertEquals("Empty input should return empty output",
                "", RegularEscapeUtil.basicEscape(""));
    }
}

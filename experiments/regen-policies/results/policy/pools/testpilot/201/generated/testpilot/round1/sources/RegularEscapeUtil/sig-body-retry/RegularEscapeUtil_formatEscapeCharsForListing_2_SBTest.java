package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // Create an instance of RegularEscapeUtil because the method is non‑static
        RegularEscapeUtil util = new RegularEscapeUtil();

        // Empty input should yield an empty string
        assertEquals("", util.formatEscapeCharsForListing(""));

        // Single character
        assertEquals(", \\a", util.formatEscapeCharsForListing("a"));

        // Multiple characters
        assertEquals(", \\a, \\b, \\c", util.formatEscapeCharsForListing("abc"));

        // Special character: backslash itself
        // Input "\" (a single backslash) should become ", \\"
        assertEquals(", \\\\", util.formatEscapeCharsForListing("\\"));
    }
}

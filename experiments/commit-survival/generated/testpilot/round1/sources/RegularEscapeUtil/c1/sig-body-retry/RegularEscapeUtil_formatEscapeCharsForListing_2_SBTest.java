package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    @Test
    public void testFormatEscapeCharsForListing() {
        // Typical multi‑character input
        String input = "abc";
        String expected = ", \\a, \\b, \\c";
        assertEquals("Formatting multiple characters failed", expected,
                util.formatEscapeCharsForListing(input));

        // Single character input
        String single = "Z";
        String expectedSingle = ", \\Z";
        assertEquals("Formatting a single character failed", expectedSingle,
                util.formatEscapeCharsForListing(single));

        // Empty string should yield an empty result
        assertEquals("Empty input should return empty string",
                "", util.formatEscapeCharsForListing(""));
    }
}

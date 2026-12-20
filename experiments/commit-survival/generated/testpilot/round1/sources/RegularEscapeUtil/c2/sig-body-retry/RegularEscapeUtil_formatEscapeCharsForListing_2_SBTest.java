package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    @Test
    public void testFormatEscapeCharsForListing() {
        RegularEscapeUtil util = new RegularEscapeUtil();

        // Typical case with several characters
        String input = "abc";
        String expected = ", \\a, \\b, \\c";
        assertEquals("Formatting of regular characters failed",
                expected,
                util.formatEscapeCharsForListing(input));

        // Empty input should yield an empty string
        assertEquals("Empty input should return empty string",
                "",
                util.formatEscapeCharsForListing(""));

        // Input containing a backslash character itself
        String backslashInput = "\\";
        String backslashExpected = ", \\\\";
        assertEquals("Backslash character should be escaped correctly",
                backslashExpected,
                util.formatEscapeCharsForListing(backslashInput));
    }
}

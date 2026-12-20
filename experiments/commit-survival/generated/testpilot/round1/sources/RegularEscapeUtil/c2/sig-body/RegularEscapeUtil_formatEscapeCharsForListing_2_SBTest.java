package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // Typical case with several characters
        String input = "abc";
        String expected = ", \\a, \\b, \\c";
        assertEquals("Formatting of regular characters failed", expected,
                RegularEscapeUtil.formatEscapeCharsForListing(input));

        // Empty input should yield an empty string
        assertEquals("Empty input should return empty string",
                "", RegularEscapeUtil.formatEscapeCharsForListing(""));

        // Input containing a backslash character itself
        String backslashInput = "\\";
        String backslashExpected = ", \\\\";
        assertEquals("Backslash character should be escaped correctly",
                backslashExpected,
                RegularEscapeUtil.formatEscapeCharsForListing(backslashInput));
    }
}

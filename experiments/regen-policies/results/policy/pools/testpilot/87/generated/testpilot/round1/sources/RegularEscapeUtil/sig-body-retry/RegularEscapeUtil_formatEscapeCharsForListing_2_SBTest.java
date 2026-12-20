package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    @Test
    public void testFormatEscapeCharsForListing() {
        RegularEscapeUtil util = new RegularEscapeUtil();

        // multiple characters
        String input = "abc";
        String expected = ", \\a, \\b, \\c";
        assertEquals(expected, util.formatEscapeCharsForListing(input));

        // single character
        assertEquals(", \\x", util.formatEscapeCharsForListing("x"));

        // empty string – should produce an empty result
        assertEquals("", util.formatEscapeCharsForListing(""));
    }
}

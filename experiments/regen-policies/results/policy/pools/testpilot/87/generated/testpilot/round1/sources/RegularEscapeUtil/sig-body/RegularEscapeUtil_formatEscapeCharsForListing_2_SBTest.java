package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // multiple characters
        String input = "abc";
        String expected = ", \\a, \\b, \\c";
        assertEquals(expected, RegularEscapeUtil.formatEscapeCharsForListing(input));

        // single character
        assertEquals(", \\x", RegularEscapeUtil.formatEscapeCharsForListing("x"));

        // empty string – should produce an empty result
        assertEquals("", RegularEscapeUtil.formatEscapeCharsForListing(""));
    }
}

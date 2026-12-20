package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_SBTest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // Empty input should yield an empty string
        assertEquals("", RegularEscapeUtil.formatEscapeCharsForListing(""));

        // Single character
        assertEquals(", \\a", RegularEscapeUtil.formatEscapeCharsForListing("a"));

        // Multiple characters
        assertEquals(", \\a, \\b, \\c", RegularEscapeUtil.formatEscapeCharsForListing("abc"));

        // Special character: backslash itself
        // Input "\" (a single backslash) should become ", \\"
        assertEquals(", \\\\", RegularEscapeUtil.formatEscapeCharsForListing("\\"));
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_STest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    @Test
    public void testFormatEscapeCharsForListing() {
        // null input should yield an empty string
        assertEquals("", util.formatEscapeCharsForListing(null));

        // empty input should also yield an empty string
        assertEquals("", util.formatEscapeCharsForListing(""));

        // typical escape characters should be prefixed with a back‑slash
        assertEquals("\\n\\r\\t", util.formatEscapeCharsForListing("nrt"));

        // a back‑slash itself should be escaped correctly (resulting in two back‑slashes)
        assertEquals("\\\\", util.formatEscapeCharsForListing("\\"));

        // mixed characters should each be prefixed with a back‑slash
        assertEquals("\\a\\b\\c", util.formatEscapeCharsForListing("abc"));
    }
}

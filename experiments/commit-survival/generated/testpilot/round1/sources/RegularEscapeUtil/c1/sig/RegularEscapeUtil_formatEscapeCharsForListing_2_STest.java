package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_STest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // null input should yield an empty string
        assertEquals("", RegularEscapeUtil.formatEscapeCharsForListing(null));

        // empty input should also yield an empty string
        assertEquals("", RegularEscapeUtil.formatEscapeCharsForListing(""));

        // typical escape characters should be prefixed with a back‑slash
        assertEquals("\\n\\r\\t", RegularEscapeUtil.formatEscapeCharsForListing("nrt"));

        // a back‑slash itself should be escaped correctly (resulting in two back‑slashes)
        assertEquals("\\\\", RegularEscapeUtil.formatEscapeCharsForListing("\\"));

        // mixed characters should each be prefixed with a back‑slash
        assertEquals("\\a\\b\\c", RegularEscapeUtil.formatEscapeCharsForListing("abc"));
    }
}

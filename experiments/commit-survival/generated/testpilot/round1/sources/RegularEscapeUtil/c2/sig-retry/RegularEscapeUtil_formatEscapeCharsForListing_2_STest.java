package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_STest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    @Test
    public void testFormatEscapeCharsForListing() {
        // Input contains a variety of escape characters and a regular character.
        String input = "\b\f\n\r\t\\A";
        // Expected representation: each escape character is shown with its Java‑escaped form.
        String expected = "\\b\\f\\n\\r\\t\\\\A";

        String actual = util.formatEscapeCharsForListing(input);
        assertEquals("The formatted escape characters should match the expected representation.", expected, actual);

        // Also verify that an empty string yields an empty result.
        assertEquals("Empty input should produce empty output.", "", util.formatEscapeCharsForListing(""));
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_STest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // Input containing a mixture of characters that need escaping and normal characters
        String input = "\t\n\r\f\b\\ABC\u0001\u00A9";
        // Expected representation:
        // \t -> \\t, \n -> \\n, \r -> \\r, \f -> \\f, \b -> \\b, \\ -> \\\\,
        // printable chars stay as‑is, control chars become \\uXXXX (lower‑case hex)
        String expected = "\\t\\n\\r\\f\\b\\\\ABC\\u0001\\u00a9";

        String actual = RegularEscapeUtil.formatEscapeCharsForListing(input);
        assertEquals("The escape characters should be formatted correctly", expected, actual);

        // Also verify that a null argument yields an empty string (as per implementation contract)
        assertEquals("Null input should produce empty string", "", RegularEscapeUtil.formatEscapeCharsForListing(null));
    }
}

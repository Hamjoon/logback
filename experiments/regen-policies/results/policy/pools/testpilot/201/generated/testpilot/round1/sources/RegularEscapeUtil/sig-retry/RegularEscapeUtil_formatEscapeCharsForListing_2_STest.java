package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_formatEscapeCharsForListing_2_STest {

    @Test
    public void testFormatEscapeCharsForListing() {
        // Test a mixture of printable, control and special characters
        String input = "\n\r\t\\abc\u0001\u0007";
        // Expected conversion:
        // \n -> \\n
        // \r -> \\r
        // \t -> \\t
        // \\ -> \\\\
        // a,b,c stay as is
        // \u0001 -> \\u0001 (generic control char)
        // \u0007 (bell) -> \\u0007
        String expected = "\\n\\r\\t\\\\abc\\u0001\\u0007";

        // Since formatEscapeCharsForListing is an instance method, create an instance first
        RegularEscapeUtil util = new RegularEscapeUtil();

        String actual = util.formatEscapeCharsForListing(input);
        assertEquals("The escape characters should be formatted correctly", expected, actual);

        // Also verify that a null argument yields an empty string (as per implementation contract)
        assertEquals("Null input should produce an empty string", "", util.formatEscapeCharsForListing(null));
    }
}

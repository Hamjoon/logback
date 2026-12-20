package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_SBTest {

    @Test
    public void testBasicEscape() {
        // String containing all supported escape sequences, an unknown escape and a solitary backslash at the end
        String input = "A\\nB\\rC\\tD\\fE\\bF\\\"G\\'H\\\\I\\xJ\\";
        String expected = "A\nB\rC\tD\fE\bF\"G'H\\I\\xJ\\";
        assertEquals("All escape sequences should be correctly interpreted", expected,
                RegularEscapeUtil.basicEscape(input));

        // A solitary backslash at the end of the string should be preserved
        String solitary = "Solo\\";
        assertEquals("A trailing solitary backslash must be kept", "Solo\\",
                RegularEscapeUtil.basicEscape(solitary));

        // Strings without any escape characters should be returned unchanged
        String plain = "NoEscapesHere";
        assertEquals("String without escapes should be unchanged", plain,
                RegularEscapeUtil.basicEscape(plain));
    }
}

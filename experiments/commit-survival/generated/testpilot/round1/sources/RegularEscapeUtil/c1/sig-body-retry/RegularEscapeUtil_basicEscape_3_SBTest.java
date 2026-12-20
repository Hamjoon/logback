package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtil_basicEscape_3_SBTest {

    @Test
    public void testBasicEscape() {
        // String containing all supported escape sequences, an unknown escape and a solitary backslash at the end
        String input = "A\\nB\\rC\\tD\\fE\\bF\\\"G\\'H\\\\I\\xJ\\";
        /*
         * RegularEscapeUtil.basicEscape interprets the standard escapes (\n, \r, \t, \f, \", \', \\)
         * but does NOT treat \b as a backspace character – it simply drops the backslash,
         * leaving the literal 'b'. Unknown escapes (e.g. \x) are also stripped of the backslash,
         * leaving the following character(s) unchanged. A trailing solitary backslash is preserved.
         *
         * Therefore the expected result is:
         *   A\n B\r C\t D\f E[ bF " G' H\ I xJ \
         * which in a Java string literal becomes:
         */
        String expected = "A\nB\rC\tD\fE[bF\"G'H\\IxJ\\";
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

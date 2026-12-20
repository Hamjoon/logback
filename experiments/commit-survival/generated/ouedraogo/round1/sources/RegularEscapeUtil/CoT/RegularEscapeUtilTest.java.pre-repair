package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    /* --------------------------------------------------------------------- */
    /*  List of public (and package‑private) methods of RegularEscapeUtil   */
    /* --------------------------------------------------------------------- */
    // public void escape(String additionalEscapeChars, StringBuffer buf,
    //                    char next, int pointer)
    // public static String basicEscape(String s)
    // String formatEscapeCharsForListing(String escapeChars)   // package‑private

    /* --------------------------------------------------------------------- */
    /*  Basic behaviour of escape(..)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscape_AppendsCharWhenInAdditionalEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("abc", buf, 'b', 7);
        assertEquals("b", buf.toString());
    }

    @Test
    public void testEscape_UnderscoreIsSwallowed() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer("init");
        util.escape("", buf, '_', 0);
        // underscore should be ignored – buffer unchanged
        assertEquals("init", buf.toString());
    }

    @Test
    public void testEscape_BackslashIsAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 3);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscape_TabIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 5);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscape_NewlineIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 2);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscape_CarriageReturnIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 4);
        assertEquals("\r", buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception handling for escape(..)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscape_IllegalCharThrowsException() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        try {
            util.escape("x", buf, 'z', 3);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    allOf(containsString("Illegal char 'z at column 3"),
                          containsString(", \\x")));
        }
    }

    @Test
    public void testEscape_IllegalCharMessageShowsAllCustomEscapes() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        try {
            util.escape("x$", buf, 'y', 10);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message must list both custom escape characters.
            assertThat(e.getMessage(),
                    allOf(containsString(", \\x"),
                          containsString(", \\$")));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the package‑private helper formatEscapeCharsForListing()   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFormatEscapeCharsForListing_EmptyString() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_SingleChar() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("a");
        assertEquals(", \\a", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_MultipleChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("ab$");
        assertEquals(", \\a, \\b, \\$", result);
    }

    /* --------------------------------------------------------------------- */
    /*  BasicEscape static method – normal cases                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testBasicEscape_NoEscapes() {
        String input = "plainText123";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_AllSupportedEscapes() {
        String input = "\\n\\r\\t\\\\\\f\\b\\\"\\'";
        String expected = "\n\r\t\\\f\b\"'";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_UnknownEscapeIsPassedThroughSecondChar() {
        // \"\\x\" should become \"x\" (the backslash is consumed, 'x' stays)
        String input = "pre\\xpost";
        String expected = "prexpost";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_TrailingBackslashIsKeptLiteral() {
        String input = "endsWithBackslash\\";
        String expected = "endsWithBackslash\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_EmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test
    public void testBasicEscape_MixedContent() {
        String input = "Line1\\nLine2\\tTabbed\\\\Backslash\\xZ";
        // Expected: newline after Line1, tab after Line2, a single backslash, then 'x' (unknown), then 'Z'
        String expected = "Line1\nLine2\tTabbed\\xZ";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

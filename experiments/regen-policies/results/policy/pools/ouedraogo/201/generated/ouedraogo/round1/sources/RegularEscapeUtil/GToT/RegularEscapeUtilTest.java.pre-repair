package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RegularEscapeUtilTest {

    /* ----------------------------------------------------------------------
     *  List of public / package‑private methods to be tested
     * ----------------------------------------------------------------------
     *
     *  1. public void escape(String escapeChars,
     *                        StringBuffer buf,
     *                        char next,
     *                        int pointer)
     *
     *  2. String formatEscapeCharsForListing(String escapeChars)   // package‑private
     *
     *  3. public static String basicEscape(String s)
     *
     * ---------------------------------------------------------------------- */

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /* ----------------------------------------------------------------------
     *  1. Tests for escape(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void escape_AppendsWhenCharInEscapeChars() {
        StringBuffer buf = new StringBuffer();
        util.escape("xyz", buf, 'y', 10);
        assertEquals("y", buf.toString());
    }

    @Test
    public void escape_UnderscoreIsSwallowed() {
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 5);
        assertEquals("start", buf.toString()); // nothing added
    }

    @Test
    public void escape_BackslashIsAppended() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 3);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void escape_TabIsConverted() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 2);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void escape_CarriageReturnIsConverted() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 4);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void escape_NewLineIsConverted() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 7);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void escape_IllegalCharThrowsException() {
        StringBuffer buf = new StringBuffer();
        try {
            util.escape("ab", buf, 'z', 12);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // verify that the message contains the illegal character, column and the extra chars list
            assertTrue(e.getMessage().contains("Illegal char 'z"));
            assertTrue(e.getMessage().contains("at column 12"));
            // the extra chars list should be ", \\a, \\b"
            assertTrue(e.getMessage().contains(", \\a, \\b"));
        }
    }

    @Test(expected = NullPointerException.class)
    public void escape_NullEscapeChars_NPE() {
        util.escape(null, new StringBuffer(), 'a', 0);
    }

    @Test(expected = NullPointerException.class)
    public void escape_NullBuffer_NPE() {
        util.escape("", null, 'a', 0);
    }

    /* ----------------------------------------------------------------------
     *  2. Tests for formatEscapeCharsForListing(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void formatEscapeCharsForListing_EmptyString() {
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    @Test
    public void formatEscapeCharsForListing_SingleChar() {
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result);
    }

    @Test
    public void formatEscapeCharsForListing_MultipleChars() {
        String result = util.formatEscapeCharsForListing("abc");
        assertEquals(", \\a, \\b, \\c", result);
    }

    @Test(expected = NullPointerException.class)
    public void formatEscapeCharsForListing_NullArgument_NPE() {
        util.formatEscapeCharsForListing(null);
    }

    /* ----------------------------------------------------------------------
     *  3. Tests for basicEscape(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void basicEscape_StandardEscapes() {
        String input = "line1\\nline2\\r\\tend\\\\";
        String expected = "line1\nline2\r\tend\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_OtherEscapesRemainLiteral() {
        String input = "a\\zb\\y";
        // 'z' and 'y' are not special, they are left as they are after the backslash is consumed
        String expected = "azb y".replace(" ", ""); // actually the method consumes the backslash and keeps the following char
        // Let's compute expected manually:
        // a \ z -> a z
        // b \ y -> b y
        // So expected = "azby"
        assertEquals("azby", RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_QuoteAndApostropheEscapes() {
        String input = "\\\"quoted\\'text\\\"";
        String expected = "\"quoted'text\"";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_FormFeedAndBackspace() {
        String input = "first\\fsecond\\bthird";
        String expected = "first\fsecond\bthird";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_NoEscapesReturnsSameString() {
        String input = "plain text";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_EmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test(expected = NullPointerException.class)
    public void basicEscape_NullArgument_NPE() {
        RegularEscapeUtil.basicEscape(null);
    }
}

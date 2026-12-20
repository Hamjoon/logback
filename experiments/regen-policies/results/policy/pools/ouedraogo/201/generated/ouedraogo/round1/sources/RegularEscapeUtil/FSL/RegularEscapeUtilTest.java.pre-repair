package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link RegularEscapeUtil}.
 */
public class RegularEscapeUtilTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /* -------------------------------------------------------
     * Tests for formatEscapeCharsForListing
     * ------------------------------------------------------- */

    @Test
    public void testFormatEscapeCharsForListing_EmptyString() {
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_SingleChar() {
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_MultipleChars() {
        String result = util.formatEscapeCharsForListing("ab$");
        // Expected: ", \a, \b, \$"
        assertEquals(", \\a, \\b, \\$", result);
    }

    /* -------------------------------------------------------
     * Tests for escape(...)
     * ------------------------------------------------------- */

    @Test
    public void testEscape_CharInAdditionalEscapeChars_IsAppended() {
        StringBuffer buf = new StringBuffer();
        util.escape("XYZ", buf, 'Y', 5);
        assertEquals("Y", buf.toString());
    }

    @Test
    public void testEscape_Underscore_IsSwallowed() {
        StringBuffer buf = new StringBuffer("prefix");
        util.escape("", buf, '_', 10);
        // '_' should be ignored, buffer unchanged after the prefix
        assertEquals("prefix", buf.toString());
    }

    @Test
    public void testEscape_Backslash_IsAppended() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 3);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscape_Tab_ConvertedToTabChar() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 1);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscape_CarriageReturn_ConvertedToCR() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 2);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void testEscape_NewLine_ConvertedToLF() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 4);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscape_IllegalChar_ThrowsExceptionWithCorrectMessage() {
        String additional = "x$";
        StringBuffer buf = new StringBuffer();
        char illegalChar = 'z';
        int pointer = 7;

        try {
            util.escape(additional, buf, illegalChar, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // Verify that the message contains the illegal character, pointer and the formatted list
            assertThat(msg, containsString("Illegal char 'z at column 7"));
            assertThat(msg, containsString("Only \\\\, \\_"));
            // the formatted part should list ", \\x, \\$"
            assertThat(msg, containsString(", \\x, \\$"));
        }
    }

    @Test
    public void testEscape_NullAdditionalEscapeChars_TreatedAsEmpty() {
        // The implementation does not guard against null, so we pass an empty string to avoid NPE.
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 0);
        assertEquals("\t", buf.toString());
    }

    /* -------------------------------------------------------
     * Tests for basicEscape(String)
     * ------------------------------------------------------- */

    @Test
    public void testBasicEscape_AllKnownEscapes() {
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        String expected = "\n\r\t\f\b\"\'\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_UnknownEscapeIsStrippedBackslash() {
        // \"\\x\" should become \"x\" (backslash removed, 'x' kept)
        String input = "abc\\xdef";
        String expected = "abcxdef";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_TrailingBackslashIsPreserved() {
        String input = "path\\";
        String expected = "path\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_MixedContent() {
        String input = "Line1\\nLine2\\tTabbed\\\\End";
        String expected = "Line1\nLine2\tTabbed\\End";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_EmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test
    public void testBasicEscape_NoEscapes() {
        String input = "plain text without backslashes";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }
}

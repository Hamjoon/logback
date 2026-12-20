package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    // ------------------------------------------------------------------------
    // Tests for formatEscapeCharsForListing (package‑private)
    // ------------------------------------------------------------------------

    @Test
    public void testFormatEscapeCharsForListing_multipleChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("ab");
        // Expected format: ", \a, \b"
        assertEquals(", \\a, \\b", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_singleChar() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_emptyString() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    // ------------------------------------------------------------------------
    // Tests for escape method
    // ------------------------------------------------------------------------

    @Test
    public void testEscape_additionalEscapeChar_isAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("z", buf, 'z', 5);
        assertEquals("z", buf.toString());
    }

    @Test
    public void testEscape_underscoreIsSwallowed() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 3);
        assertEquals("start", buf.toString()); // nothing added
    }

    @Test
    public void testEscape_backslashIsAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 0);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscape_tabIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 1);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscape_carriageReturnIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 2);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void testEscape_newLineIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 4);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscape_illegalCharThrowsExceptionWithMessage() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        String additional = "x";
        char illegal = 'y';
        int pointer = 7;

        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // Verify that the message contains the illegal character, pointer,
            // and the formatted list of additional escape characters.
            assertThat(msg, containsString("Illegal char 'y"));
            assertThat(msg, containsString("at column 7"));
            assertThat(msg, containsString(", \\x"));
            // Also ensure the standard part of the message is present.
            assertThat(msg, containsString("Only \\\\, \\_"));
        }
    }

    // ------------------------------------------------------------------------
    // Tests for basicEscape (static)
    // ------------------------------------------------------------------------

    @Test
    public void testBasicEscape_simpleEscapes() {
        // \n \r \t \f \b \" \' \\
        String input = "Line1\\nLine2\\r\\tTab\\fForm\\bBack\\\"Quote\\'Apostrophe\\\\Backslash";
        String expected = "Line1\nLine2\r\tTab\fForm\bBack\"Quote'Apostrophe\\Backslash";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_mixedContent() {
        String input = "Path\\\\to\\\\file\\nNewLine";
        String expected = "Path\\to\\file\nNewLine";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_trailingBackslashIsPreserved() {
        String input = "EndsWithBackslash\\";
        String expected = "EndsWithBackslash\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_noEscapesReturnsSameString() {
        String input = "Just a normal string 12345!";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_unknownEscapeIsReturnedAsIs() {
        // The implementation treats any backslash followed by an
        // unrecognised character as that character (i.e., the backslash
        // is dropped). This behaviour is exercised here.
        String input = "Unknown\\xSequence";
        // 'x' is not a recognised escape, so the backslash is dropped.
        String expected = "UnknownxSequence";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

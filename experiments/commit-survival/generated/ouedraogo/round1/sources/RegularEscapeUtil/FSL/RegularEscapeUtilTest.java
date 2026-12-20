package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    // -----------------------------------------------------------------------
    // Tests for formatEscapeCharsForListing
    // -----------------------------------------------------------------------

    @Test
    public void testFormatEscapeCharsForListingEmpty() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("");
        assertEquals("Empty escape list should produce empty string", "", result);
    }

    @Test
    public void testFormatEscapeCharsForListingSingleChar() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result);
    }

    @Test
    public void testFormatEscapeCharsForListingMultipleChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("ab$");
        // order must be preserved
        assertEquals(", \\a, \\b, \\$", result);
    }

    // -----------------------------------------------------------------------
    // Tests for escape(String, StringBuffer, char, int)
    // -----------------------------------------------------------------------

    @Test
    public void testEscapeAppendsWhenCharInAdditionalEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // 'x' is declared as an additional escape char, should be appended verbatim
        util.escape("x", buf, 'x', 5);
        assertEquals("x", buf.toString());
    }

    @Test
    public void testEscapeSwallowsUnderscoreWhenNotInAdditionalEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer("pre");
        util.escape("", buf, '_', 10);
        // underscore is swallowed – buffer unchanged after "pre"
        assertEquals("pre", buf.toString());
    }

    @Test
    public void testEscapeAppendsUnderscoreWhenDeclaredInAdditionalEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("_", buf, '_', 0);
        assertEquals("_", buf.toString());
    }

    @Test
    public void testEscapeBackslashIsAlwaysAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 3);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscapeTabConversion() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 1);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscapeCarriageReturnConversion() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 2);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void testEscapeNewlineConversion() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 4);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscapeIllegalCharacterThrowsException() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        String additional = "ab";
        int pointer = 7;
        try {
            util.escape(additional, buf, 'z', pointer);
            fail("Expected IllegalArgumentException for illegal escape char");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the illegal character, pointer and the additional chars list
            assertThat(e.getMessage(), allOf(
                    containsString("Illegal char 'z"),
                    containsString("at column 7"),
                    containsString(", \\a, \\b") // formatted list from additional chars
            ));
        }
    }

    @Test
    public void testEscapeAdditionalEscapeCharsTakePrecedenceOverControlSequences() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // 't' is also a control char, but because it appears in the additional list it should be copied literally
        util.escape("t", buf, 't', 0);
        assertEquals("t", buf.toString());
    }

    // -----------------------------------------------------------------------
    // Tests for basicEscape(String)
    // -----------------------------------------------------------------------

    @Test
    public void testBasicEscapeSimpleSequences() {
        String input = "line1\\nline2\\r\\tend";
        String expected = "line1\nline2\r\tend";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeAllSupportedEscapes() {
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        String expected = "\n\r\t\f\b\"\'\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeUnknownEscapeIsStrippedOfBackslash() {
        // Unknown escape sequence like \x should become just 'x' (backslash removed)
        String input = "a\\xb\\yc";
        String expected = "axbyc";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeTrailingBackslashIsKept() {
        String input = "path\\";
        String expected = "path\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeMixedContent() {
        String input = "C:\\\\toto\\nfile\\t.log";
        // Explanation:
        // C:\\\\toto   -> C:\\toto (first \\ becomes \, second \\ becomes \)
        // \n          -> newline
        // file\\t.log -> file\t.log (\\ -> \, \t -> tab)
        String expected = "C:\\toto\nfile\t.log";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeEmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }
}

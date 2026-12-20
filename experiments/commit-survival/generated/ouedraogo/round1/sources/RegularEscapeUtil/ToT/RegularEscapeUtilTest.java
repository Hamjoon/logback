package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /* -------------------------------------------------
       Tests for the escape(...) method
       ------------------------------------------------- */

    @Test
    public void escape_AppendsCharWhenInAdditionalEscapeChars() {
        String additional = "xYz";
        StringBuffer buf = new StringBuffer();
        util.escape(additional, buf, 'Y', 10);
        assertEquals("Y", buf.toString());
    }

    @Test
    public void escape_SwallowsUnderscoreSequence() {
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 5);
        // underscore should be ignored, buffer unchanged
        assertEquals("start", buf.toString());
    }

    @Test
    public void escape_EscapesBackslash() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 3);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void escape_EscapesTab() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 7);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void escape_EscapesCarriageReturn() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 12);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void escape_EscapesNewLine() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 1);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void escape_ThrowsOnIllegalChar_WithCorrectMessage() {
        String additional = "ab";
        StringBuffer buf = new StringBuffer();
        char illegal = 'Z';
        int pointer = 42;
        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected message contains the illegal char and pointer,
            // plus the list of additional escape chars formatted correctly
            String expectedList = ", \\a, \\b";
            assertThat(e.getMessage(),
                    allOf(
                            containsString("Illegal char 'Z at column 42"),
                            containsString("Only \\\\, \\_" + expectedList + ", \\t, \\n, \\r combinations are allowed")
                    ));
        }
    }

    @Test
    public void escape_AdditionalEscapeCharsAreListedInMessageInOrder() {
        String additional = "x$%";
        StringBuffer buf = new StringBuffer();
        char illegal = 'q';
        int pointer = 5;
        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String expectedList = ", \\x, \\$, \\%";
            assertThat(e.getMessage(), containsString(expectedList));
        }
    }

    /* -------------------------------------------------
       Tests for the formatEscapeCharsForListing(...) method
       ------------------------------------------------- */

    @Test
    public void formatEscapeCharsForListing_EmptyString_ReturnsEmpty() {
        assertEquals("", util.formatEscapeCharsForListing(""));
    }

    @Test
    public void formatEscapeCharsForListing_SingleChar() {
        assertEquals(", \\z", util.formatEscapeCharsForListing("z"));
    }

    @Test
    public void formatEscapeCharsForListing_MultipleChars() {
        assertEquals(", \\a, \\b, \\c", util.formatEscapeCharsForListing("abc"));
    }

    /* -------------------------------------------------
       Tests for the static basicEscape(String) method
       ------------------------------------------------- */

    @Test
    public void basicEscape_ConvertsStandardEscapes() {
        String input = "line1\\nline2\\tTabbed\\rCarriage\\fForm\\bBackspace\\\\Slash\\\"Quote\\'Apostrophe";
        String expected = "line1\nline2\tTabbed\rCarriage\fForm\bBackspace\\Slash\"Quote'Apostrophe";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_LeavesUnknownEscapesUntouched() {
        String input = "unknown\\x\\y\\z";
        // The implementation treats any backslash followed by an unrecognised char as that char.
        // Hence \\x becomes 'x', \\y becomes 'y', etc.
        String expected = "unknownxyz";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_EscapesBackslashAtStringEnd() {
        String input = "endsWithBackslash\\";
        // The trailing backslash is not part of an escape sequence and should be kept.
        String expected = "endsWithBackslash\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_EmptyString_ReturnsEmpty() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test
    public void basicEscape_NoEscapes_ReturnsSameString() {
        String input = "plain text without escapes";
        assertSame(input, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_ConsecutiveEscapes() {
        String input = "\\n\\t\\r";
        String expected = "\n\t\r";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_MixedEscapedAndLiteralBackslashes() {
        String input = "path\\\\to\\\\file\\nnewLine";
        String expected = "path\\to\\file\nnewLine";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

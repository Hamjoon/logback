package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    // -------------------------------------------------------------------------
    // Tests for the instance method `escape`
    // -------------------------------------------------------------------------

    @Test
    public void testEscapeAppendsCustomCharWhenInEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // 'x' is provided as an additional escape character
        util.escape("x", buf, 'x', 10);
        assertEquals("x", buf.toString());
    }

    @Test
    public void testEscapeSwallowsUnderscore() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // '_' should be ignored (swallowed)
        util.escape("", buf, '_', 1);
        assertEquals("", buf.toString());
    }

    @Test
    public void testEscapeBackslashIsAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, '\\', 2);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscapeTabNewlineCarriageReturn() {
        RegularEscapeUtil util = new RegularEscapeUtil();

        StringBuffer tabBuf = new StringBuffer();
        util.escape("", tabBuf, 't', 3);
        assertEquals("\t", tabBuf.toString());

        StringBuffer nlBuf = new StringBuffer();
        util.escape("", nlBuf, 'n', 4);
        assertEquals("\n", nlBuf.toString());

        StringBuffer crBuf = new StringBuffer();
        util.escape("", crBuf, 'r', 5);
        assertEquals("\r", crBuf.toString());
    }

    @Test
    public void testEscapeIllegalCharThrowsExceptionWithCorrectMessage() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        String escapeChars = "x";

        try {
            util.escape(escapeChars, buf, 'z', 7);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Build the expected fragment of the message
            String expectedFragment = "Illegal char 'z at column 7. Only \\\\, \\_"
                    + ", \\x, \\t, \\n, \\r combinations are allowed as escape characters.";
            assertThat(e.getMessage(), is(expectedFragment));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for the package‑private method `formatEscapeCharsForListing`
    // -------------------------------------------------------------------------

    @Test
    public void testFormatEscapeCharsForListingEmptyString() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    @Test
    public void testFormatEscapeCharsForListingMultipleChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("ab");
        // Expected: ", \a, \b"  (actually ", \a, \b" with escaped backslashes)
        assertEquals(", \\a, \\b", result);
    }

    // -------------------------------------------------------------------------
    // Tests for the static method `basicEscape`
    // -------------------------------------------------------------------------

    @Test
    public void testBasicEscapeStandardSequences() {
        // \n, \r, \t, \f, \b, \", \', \\
        String input = "Line1\\nLine2\\r\\tTab\\fForm\\bBackspace\\\"Quote\\'Apostrophe\\\\Backslash";
        String expected = "Line1\nLine2\r\tTab\fForm\bBackspace\"Quote'Apostrophe\\Backslash";

        String actual = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testBasicEscapeUnknownEscapeLeavesCharUnchanged() {
        // Unknown escape sequence \x should result in just 'x' (backslash is consumed)
        String input = "Hello\\xWorld";
        String expected = "HelloxWorld";

        String actual = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testBasicEscapeMixedContent() {
        // Mix of escaped and plain characters
        String input = "Path\\\\to\\\\file\\nNewLine\\tTab\\zZ";
        // Explanation:
        //   \\\\ -> \
        //   \\ -> \
        //   \n -> newline
        //   \t -> tab
        //   \z -> just 'z' (unknown escape)
        //   Z stays as is
        String expected = "Path\\to\\file\nNewLine\tTabzZ";

        String actual = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testBasicEscapeEndsWithBackslash() {
        // A trailing backslash with no following character should be kept as is
        String input = "EndsWithBackslash\\";
        String expected = "EndsWithBackslash\\";

        String actual = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, actual);
    }
}

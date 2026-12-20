package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    // -----------------------------------------------------------------------
    // List of public methods (including inherited ones) in RegularEscapeUtil
    // -----------------------------------------------------------------------
    // 1. void escape(String escapeChars, StringBuffer buf, char next, int pointer)
    // 2. static String basicEscape(String s)

    // -----------------------------------------------------------------------
    // Basic functional tests for escape(...)
    // -----------------------------------------------------------------------
    @Test
    public void testEscapeAppendsCharFromEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("x", buf, 'x', 0);
        assertEquals("x", buf.toString());
    }

    @Test
    public void testEscapeSwallowsUnderscore() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 10);
        // '_' is swallowed – buffer must stay unchanged
        assertEquals("start", buf.toString());
    }

    @Test
    public void testEscapeBackslashIsAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 1);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscapeTabCharacter() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 2);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscapeCarriageReturnCharacter() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 3);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void testEscapeNewlineCharacter() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 4);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscapeIllegalCharacterThrowsException() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        String escapeChars = "z";
        char illegalChar = 'a';
        int pointer = 5;

        try {
            util.escape(escapeChars, buf, illegalChar, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            // Verify that the message contains the offending character, pointer,
            // and the list of allowed escape characters (including the custom one)
            assertThat(ex.getMessage(), allOf(
                    containsString("Illegal char 'a at column 5"),
                    containsString(", \\z"),
                    containsString(", \\t, \\n, \\r")
            ));
        }
    }

    // -----------------------------------------------------------------------
    // Tests for the package‑private helper formatEscapeCharsForListing(...)
    // -----------------------------------------------------------------------
    @Test
    public void testFormatEscapeCharsForListingSingleChar() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result);
    }

    @Test
    public void testFormatEscapeCharsForListingMultipleChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("ab");
        assertEquals(", \\a, \\b", result);
    }

    @Test
    public void testFormatEscapeCharsForListingEmptyString() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    // -----------------------------------------------------------------------
    // Tests for the static basicEscape(String) method
    // -----------------------------------------------------------------------
    @Test
    public void testBasicEscapeStandardSequences() {
        String input = "line1\\nline2\\tend\\r\\\\";
        String expected = "line1\nline2\tend\r\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeFormFeedAndBackspace() {
        String input = "a\\fb\\bc";
        String expected = "a\f b\bc".replace(" ", ""); // remove the space added for readability
        // Actually the expected string is: a\f b\bc (where \f is form feed and \b is backspace)
        // Build it explicitly:
        expected = "a" + '\f' + "b" + '\b' + "c";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeQuotesAndSingleQuote() {
        String input = "\\\"abc\\'def";
        String expected = "\"abc'def";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeUnknownEscapeIsPassedThroughWithoutBackslash() {
        String input = "abc\\xdef";
        String expected = "abcxdef";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeEndsWithLoneBackslash() {
        String input = "path\\";
        String expected = "path\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscapeEmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test(expected = NullPointerException.class)
    public void testBasicEscapeNullInputThrowsNPE() {
        RegularEscapeUtil.basicEscape(null);
    }
}

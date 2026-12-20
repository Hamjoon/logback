package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /* -------------------------------------------------------------
     * Tests for public void escape(String escapeChars, StringBuffer buf,
     *                               char next, int pointer)
     * ------------------------------------------------------------- */

    @Test
    public void escape_AppendsCharWhenInEscapeChars() {
        StringBuffer buf = new StringBuffer();
        util.escape("xyz", buf, 'y', 5);
        assertEquals("y", buf.toString());
    }

    @Test
    public void escape_SwallowUnderscore() {
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 10);
        assertEquals("start", buf.toString()); // unchanged
    }

    @Test
    public void escape_AppendsBackslash() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 0);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void escape_ConvertsTab() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 1);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void escape_ConvertsCarriageReturn() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 2);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void escape_ConvertsNewLine() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 3);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void escape_ThrowsExceptionForIllegalChar_WithCorrectMessage() {
        String escapeChars = "ab";
        StringBuffer buf = new StringBuffer();
        char illegal = 'z';
        int pointer = 42;

        try {
            util.escape(escapeChars, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // message must contain the illegal character and pointer
            assertThat(msg, containsString("Illegal char 'z"));
            assertThat(msg, containsString("at column 42"));
            // and must list the additional escape chars prefixed with ", \"
            assertThat(msg, containsString(", \\a"));
            assertThat(msg, containsString(", \\b"));
        }
    }

    @Test
    public void escape_ThrowsExceptionWhenEscapeCharsEmpty_StillListsNone() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char illegal = 'x';
        int pointer = 5;

        try {
            util.escape(escapeChars, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // No additional escape chars should be listed (empty string)
            assertThat(msg, not(containsString(",")));
            assertThat(msg, containsString("Illegal char 'x"));
            assertThat(msg, containsString("at column 5"));
        }
    }

    /* -------------------------------------------------------------
     * Tests for public static String basicEscape(String s)
     * ------------------------------------------------------------- */

    @Test
    public void basicEscape_ConvertsStandardEscapes() {
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        String expected = "\n\r\t\f\b\"'\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_LeavesUnescapedCharactersIntact() {
        String input = "abcXYZ123!@#";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_HandlesTrailingBackslash() {
        String input = "path\\";
        // trailing backslash is not followed by a recognized escape, so it stays
        assertEquals("path\\", RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_UnknownEscapeSequenceStripsBackslash() {
        String input = "Hello\\xWorld";
        // '\\' is removed, 'x' stays
        assertEquals("HelloxWorld", RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_EmptyStringReturnsEmpty() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test
    public void basicEscape_MultipleConsecutiveEscapes() {
        String input = "\\n\\n\\t\\t\\\\\\\\";
        String expected = "\n\n\t\t\\\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_MixedContent() {
        String input = "Line1\\nLine2\\tTabbed\\\\Backslash";
        String expected = "Line1\nLine2\tTabbed\\Backslash";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

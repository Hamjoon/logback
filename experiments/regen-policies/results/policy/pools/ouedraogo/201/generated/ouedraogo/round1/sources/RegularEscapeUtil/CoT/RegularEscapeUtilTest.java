package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    // ------------------------------------------------------------------------
    // Public method signatures extracted from RegularEscapeUtil
    // ------------------------------------------------------------------------
    // void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer)
    // static String basicEscape(String s)

    // ------------------------------------------------------------------------
    // Basic functionality tests for escape(...)
    // ------------------------------------------------------------------------

    @Test
    public void testEscape_AppendsAdditionalEscapeChar() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("x", buf, 'x', 5);
        assertEquals("x", buf.toString());
    }

    @Test
    public void testEscape_UnderscoreIsSwallowed() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 0);
        // '_' should be ignored, buffer unchanged
        assertEquals("start", buf.toString());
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
        util.escape("", buf, 't', 1);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscape_CarriageReturnIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 2);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void testEscape_NewlineIsConverted() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 7);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscape_IllegalCharThrowsException_WithFormattedEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        String additional = "ab";
        char illegal = 'z';
        int pointer = 10;

        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the illegal character, pointer and the formatted list
            assertThat(e.getMessage(), allOf(
                    containsString("Illegal char 'z at column 10"),
                    containsString(", \\a"),
                    containsString(", \\b")
            ));
        }
    }

    // ------------------------------------------------------------------------
    // Tests for the private helper formatEscapeCharsForListing indirectly via
    // the exception message of escape(...)
    // ------------------------------------------------------------------------

    @Test
    public void testEscape_ExceptionMessage_IncludesAllAdditionalEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();
        String additional = "xyz";
        char illegal = '#';
        int pointer = 4;

        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message should list each additional escape char prefixed with ", \"
            assertThat(e.getMessage(), allOf(
                    containsString(", \\x"),
                    containsString(", \\y"),
                    containsString(", \\z")
            ));
        }
    }

    // ------------------------------------------------------------------------
    // BasicEscape static method tests
    // ------------------------------------------------------------------------

    @Test
    public void testBasicEscape_NoEscapesReturnsSameString() {
        String input = "plainText123";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_AllSupportedEscapes() {
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        String expected = "\n\r\t\f\b\"\'\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_MixedEscapesAndNormalChars() {
        String input = "path\\c:\\\\toto\\file.log";
        // Explanation:
        //   \\c   -> backslash consumed, 'c' stays (no special handling)
        //   :     -> unchanged
        //   \\    -> escaped backslash -> '\'
        //   toto  -> unchanged
        //   \\f   -> escaped backslash -> '\'
        //   ile.log -> unchanged
        String expected = "pathc:\\toto\\file.log";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_TrailingBackslashIsPreserved() {
        String input = "endOfLine\\";
        String expected = "endOfLine\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void testBasicEscape_EmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    @Test(expected = NullPointerException.class)
    public void testBasicEscape_NullInputThrowsNPE() {
        RegularEscapeUtil.basicEscape(null);
    }
}

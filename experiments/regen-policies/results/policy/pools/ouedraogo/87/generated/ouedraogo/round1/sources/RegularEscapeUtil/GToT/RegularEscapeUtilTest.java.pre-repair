package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    // -----------------------------------------------------------------------
    // Helper to create a fresh instance for each test
    // -----------------------------------------------------------------------
    private RegularEscapeUtil createUtil() {
        return new RegularEscapeUtil();
    }

    // -----------------------------------------------------------------------
    // Tests for public void escape(String escapeChars, StringBuffer buf, char next, int pointer)
    // -----------------------------------------------------------------------

    @Test
    public void testEscape_AppendsCharWhenInEscapeChars() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("abc", buf, 'b', 0);
        assertEquals("b", buf.toString());
    }

    @Test
    public void testEscape_UnderscoreIsSwallowed() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '_', 5);
        assertEquals("", buf.toString());
    }

    @Test
    public void testEscape_BackslashIsAppended() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 2);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscape_TabIsConverted() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 't', 1);
        assertEquals("\t", buf.toString());
    }

    @Test
    public void testEscape_CarriageReturnIsConverted() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'r', 3);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void testEscape_NewLineIsConverted() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'n', 4);
        assertEquals("\n", buf.toString());
    }

    @Test
    public void testEscape_IllegalCharacterThrowsException() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        String escapeChars = "x";
        char illegalChar = 'z';
        int pointer = 10;
        try {
            util.escape(escapeChars, buf, illegalChar, pointer);
            fail("Expected IllegalArgumentException for illegal escape character");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertThat(msg, containsString("Illegal char 'z at column 10"));
            // the dynamically generated part should contain ", \\x"
            assertThat(msg, containsString(", \\x"));
        }
    }

    @Test
    public void testEscape_NullEscapeCharsThrowsNPE() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        try {
            util.escape(null, buf, 'a', 0);
            fail("Expected NullPointerException when escapeChars is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // -----------------------------------------------------------------------
    // Tests for String formatEscapeCharsForListing(String escapeChars)
    // (package‑private, accessible because test is in the same package)
    // -----------------------------------------------------------------------

    @Test
    public void testFormatEscapeCharsForListing_EmptyString() {
        RegularEscapeUtil util = createUtil();
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_SingleChar() {
        RegularEscapeUtil util = createUtil();
        String result = util.formatEscapeCharsForListing("a");
        assertEquals(", \\a", result);
    }

    @Test
    public void testFormatEscapeCharsForListing_MultipleChars() {
        RegularEscapeUtil util = createUtil();
        String result = util.formatEscapeCharsForListing("ab");
        assertEquals(", \\a, \\b", result);
    }

    // -----------------------------------------------------------------------
    // Tests for public static String basicEscape(String s)
    // -----------------------------------------------------------------------

    @Test
    public void testBasicEscape_NoEscapes() {
        String input = "plainText123";
        String output = RegularEscapeUtil.basicEscape(input);
        assertEquals(input, output);
    }

    @Test
    public void testBasicEscape_AllSupportedEscapes() {
        String input = "a\\nb\\rc\\td\\fe\\b\\\"\\'\\\\";
        // Expected: a<newline>b<carriage return>c<tab>d<formfeed>e<backspace>"'\
        String expected = "a\nb\r" + "c\t" + "d\f" + "e\b" + "\"'" + "\\";
        String output = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, output);
    }

    @Test
    public void testBasicEscape_UnknownEscapeIsLeftAsLiteral() {
        String input = "a\\xz";
        // \"\\x\" is not a recognised escape, so it becomes "x"
        String expected = "axz";
        String output = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, output);
    }

    @Test
    public void testBasicEscape_TrailingBackslashIsPreserved() {
        String input = "path\\";
        String expected = "path\\";
        String output = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, output);
    }

    @Test
    public void testBasicEscape_EmptyStringReturnsEmpty() {
        String output = RegularEscapeUtil.basicEscape("");
        assertEquals("", output);
    }

    @Test
    public void testBasicEscape_ConsecutiveEscapes() {
        String input = "\\n\\t\\r";
        String expected = "\n\t\r";
        String output = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, output);
    }

    // -----------------------------------------------------------------------
    // Additional edge‑case test: escape with additionalEscapeChars that also contain special chars
    // -----------------------------------------------------------------------
    @Test
    public void testEscape_WithAdditionalEscapeCharsIncludingSpecialOnes() {
        RegularEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        // 'x' is added to the list of allowed escaped characters
        util.escape("x", buf, 'x', 7);
        assertEquals("x", buf.toString());
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

/**
 * Comprehensive JUnit4 test suite for {@link RegularEscapeUtil}.
 */
public class RegularEscapeUtilTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /* -----------------------------------------------------------
     * Tests for the public escape(...) method
     * ----------------------------------------------------------- */

    @Test
    public void escape_AppendsCharWhenInAdditionalEscapeChars() {
        StringBuffer buf = new StringBuffer("pre");
        util.escape("xyz", buf, 'x', 3);
        assertEquals("prex", buf.toString());

        // also test a different char from the list
        buf.setLength(0);
        util.escape("ab", buf, 'b', 1);
        assertEquals("b", buf.toString());
    }

    @Test
    public void escape_UnderscoreIsSwallowed() {
        StringBuffer buf = new StringBuffer("start");
        util.escape("", buf, '_', 5);
        // underscore should not be added
        assertEquals("start", buf.toString());
    }

    @Test
    public void escape_BackslashIsAppended() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 0);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void escape_RecognisedControlCharsAreConverted() {
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, 't', 0);
        assertEquals("\t", buf.toString());

        buf.setLength(0);
        util.escape("", buf, 'n', 0);
        assertEquals("\n", buf.toString());

        buf.setLength(0);
        util.escape("", buf, 'r', 0);
        assertEquals("\r", buf.toString());
    }

    @Test
    public void escape_IllegalCharacterThrowsExceptionWithCorrectMessage() {
        String additional = "ab";
        char illegalChar = 'c';
        int pointer = 10;

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                util.escape(additional, new StringBuffer(), illegalChar, pointer));

        String expectedSnippet = "Illegal char 'c at column 10. Only \\, \\_, \\a, \\b, \\t, \\n, \\r combinations are allowed as escape characters.";
        assertEquals(expectedSnippet, ex.getMessage());
    }

    /* -----------------------------------------------------------
     * Tests for the package‑private formatEscapeCharsForListing(...)
     * ----------------------------------------------------------- */

    @Test
    public void formatEscapeCharsForListing_EmptyStringReturnsEmpty() {
        assertEquals("", util.formatEscapeCharsForListing(""));
    }

    @Test
    public void formatEscapeCharsForListing_SingleCharacter() {
        assertEquals(", \\x", util.formatEscapeCharsForListing("x"));
    }

    @Test
    public void formatEscapeCharsForListing_MultipleCharacters() {
        assertEquals(", \\a, \\b, \\c", util.formatEscapeCharsForListing("abc"));
    }

    /* -----------------------------------------------------------
     * Tests for the static basicEscape(String) method
     * ----------------------------------------------------------- */

    @Test
    public void basicEscape_TranslatesAllSupportedEscapes() {
        String input = "A\\nB\\rC\\tD\\fE\\\"F\\'G\\\\H\\zI";
        String expected = "A\nB\rC\tD\fE\"F'G\\HzI";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_LeavesUnescapedCharactersUntouched() {
        String plain = "Just a plain string 12345!";
        assertEquals(plain, RegularEscapeUtil.basicEscape(plain));
    }

    @Test
    public void basicEscape_TrailingBackslashIsPreserved() {
        String input = "ends\\";
        assertEquals("ends\\", RegularEscapeUtil.basicEscape(input));
    }

    @Test
    public void basicEscape_UnknownEscapeSequenceIsReducedToTheCharItself() {
        // According to the implementation, an unknown escape like \x becomes just 'x'
        String input = "foo\\xbar";
        String expected = "foobar";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

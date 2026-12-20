package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /** 
     * Verify that characters listed in the additionalEscapeChars string are appended verbatim.
     */
    @Test
    public void testEscape_AppendsAdditionalEscapeChars() {
        String additional = "abc";
        StringBuffer buf = new StringBuffer();

        // each character from additional should be appended directly
        for (char ch : additional.toCharArray()) {
            util.escape(additional, buf, ch, 0);
        }

        assertEquals("abc", buf.toString());
    }

    /**
     * Verify that the special '_' escape sequence is swallowed (i.e., produces no output).
     */
    @Test
    public void testEscape_UnderscoreIsSwallowed() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '_', 5);
        assertEquals("", buf.toString());
    }

    /**
     * Verify that a backslash escaped as "\\" is appended as a single backslash.
     */
    @Test
    public void testEscape_BackslashIsPreserved() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 1);
        assertEquals("\\", buf.toString());
    }

    /**
     * Verify that standard Java escape sequences are translated correctly.
     */
    @Test
    public void testEscape_StandardEscapes() {
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, 't', 0);
        util.escape("", buf, 'r', 1);
        util.escape("", buf, 'n', 2);

        assertEquals("\t\r\n", buf.toString());
    }

    /**
     * Verify that an illegal escape character results in an IllegalArgumentException
     * with a message that contains the offending character, its column and the list
     * of allowed extra escape characters (if any).
     */
    @Test
    public void testEscape_IllegalCharacterThrowsException() {
        String additional = "xz";
        StringBuffer buf = new StringBuffer();
        char illegal = 'q';
        int pointer = 42;

        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // check that the message mentions the illegal character and column
            assertThat(msg, containsString("Illegal char 'q"));
            assertThat(msg, containsString("at column 42"));
            // the generated list should include the additional characters prefixed by ", \"
            assertThat(msg, containsString(", \\x"));
            assertThat(msg, containsString(", \\z"));
            // also the default allowed escapes should be present
            assertThat(msg, containsString("\\t"));
            assertThat(msg, containsString("\\n"));
            assertThat(msg, containsString("\\r"));
            assertThat(msg, containsString("\\\\"));
            assertThat(msg, containsString("\\_"));
        }
    }

    /**
     * Verify the formatEscapeCharsForListing helper produces the correct comma‑separated
     * string for a given set of characters.
     */
    @Test
    public void testFormatEscapeCharsForListing() {
        // Direct package‑private access since the test resides in the same package
        String result = util.formatEscapeCharsForListing("ab*");
        // Expected: ", \a, \b, \*"
        assertEquals(", \\a, \\b, \\*", result);
    }

    /**
     * Verify that basicEscape correctly translates known escape sequences and leaves
     * unknown sequences untouched (i.e., the backslash is removed and the following
     * character is emitted as‑is).
     */
    @Test
    public void testBasicEscape_KnownAndUnknownSequences() {
        // Contains all known escapes plus an unknown "\x"
        String input = "Line1\\nLine2\\tTab\\rCarriage\\\\Backslash\\fForm\\bBackspace\\\"Quote\\'Apostrophe\\xX";
        String expected = "Line1\nLine2\tTab\rCarriage\\Backslash\fForm\bBackspace\"Quote'ApostropheX";
        String actual = RegularEscapeUtil.basicEscape(input);
        assertEquals(expected, actual);
    }

    /**
     * Verify that basicEscape returns an empty string when given an empty input.
     */
    @Test
    public void testBasicEscape_EmptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    /**
     * Verify that a trailing backslash without a following character is preserved.
     */
    @Test
    public void testBasicEscape_TrailingBackslash() {
        String input = "path\\";
        String expected = "path\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Verify that multiple consecutive backslashes are collapsed correctly.
     */
    @Test
    public void testBasicEscape_MultipleBackslashes() {
        String input = "C:\\\\Program Files\\\\App";
        String expected = "C:\\Program Files\\App";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    private final IEscapeUtil util = new AsIsEscapeUtil();

    /**
     * Typical use: a normal printable character is escaped.
     */
    @Test
    public void escape_AppendsBackslashAndNextChar_ForNormalCharacter() {
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'A';
        util.escape("any", buf, next, 0);
        // Expected: original content + backslash + the character
        assertEquals("prefix\\A", buf.toString());
    }

    /**
     * Edge case: the next character is a backslash itself.
     * The method should still prepend a backslash, resulting in two backslashes.
     */
    @Test
    public void escape_AppendsBackslashWhenNextCharIsBackslash() {
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        util.escape(null, buf, next, 123);
        assertEquals("\\\\", buf.toString());
    }

    /**
     * Edge case: the next character is a whitespace (space, tab, newline).
     * The method must not treat them specially.
     */
    @Test
    public void escape_AppendsBackslashAndWhitespaceCharacters() {
        StringBuffer bufSpace = new StringBuffer();
        util.escape("", bufSpace, ' ', 5);
        assertEquals("\\ ", bufSpace.toString());

        StringBuffer bufTab = new StringBuffer();
        util.escape("", bufTab, '\t', 5);
        assertEquals("\\\t", bufTab.toString());

        StringBuffer bufNewline = new StringBuffer();
        util.escape("", bufNewline, '\n', 5);
        assertEquals("\\\n", bufNewline.toString());
    }

    /**
     * Edge case: the escapeChars argument is null.
     * The method should ignore it and still work correctly.
     */
    @Test
    public void escape_IgnoresNullEscapeChars() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'Z', 0);
        assertEquals("\\Z", buf.toString());
    }

    /**
     * Edge case: the pointer argument is irrelevant.
     * Varying it should not affect the result.
     */
    @Test
    public void escape_IgnoresPointerValue() {
        StringBuffer buf1 = new StringBuffer();
        util.escape("", buf1, 'X', -1);
        StringBuffer buf2 = new StringBuffer();
        util.escape("", buf2, 'X', 999);
        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\X", buf1.toString());
    }

    /**
     * Error scenario: passing a null StringBuffer should result in NullPointerException.
     * The contract of the method (as per its implementation) does not guard against null buffers.
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullBuffer_ThrowsNPE() {
        util.escape("", null, 'Y', 0);
    }

    /**
     * Verify that multiple sequential calls concatenate correctly.
     */
    @Test
    public void escape_MultipleCalls_AccumulateCorrectly() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'a', 0);
        util.escape("", buf, 'b', 0);
        util.escape("", buf, 'c', 0);
        assertEquals("\\a\\b\\c", buf.toString());
    }

    /**
     * Verify that the method does not modify the escapeChars string.
     * (Since the implementation does not use it, the original string should stay unchanged.)
     */
    @Test
    public void escape_DoesNotModifyEscapeCharsString() {
        String escapeChars = "original";
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, 'd', 0);
        // Ensure escapeChars is unchanged
        assertEquals("original", escapeChars);
        assertEquals("\\d", buf.toString());
    }

    /**
     * Verify behavior when the buffer already contains escape sequences.
     * The method should simply append another backslash‑character pair.
     */
    @Test
    public void escape_AppendsToExistingEscapeSequences() {
        StringBuffer buf = new StringBuffer("\\e\\f");
        util.escape("", buf, 'g', 0);
        assertEquals("\\e\\f\\g", buf.toString());
    }

    /**
     * Verify that the method works with Unicode characters beyond the ASCII range.
     */
    @Test
    public void escape_HandlesUnicodeCharacters() {
        StringBuffer buf = new StringBuffer();
        char greekOmega = '\u03A9'; // Ω
        util.escape("", buf, greekOmega, 0);
        assertEquals("\\" + greekOmega, buf.toString());
    }

}

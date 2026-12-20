package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Basic case: the character to be escaped is present in the escapeChars string.
     * The method should append the character itself without a preceding backslash.
     */
    @Test
    public void testEscapeCharInEscapeCharsAppendedWithoutBackslash() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'b';
        int pointer = 0; // pointer is not used by the implementation

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("prefixb", buf.toString());
    }

    /**
     * Basic case: the character to be escaped is NOT present in the escapeChars string.
     * The method should prepend a backslash before the character.
     */
    @Test
    public void testEscapeCharNotInEscapeCharsPrependsBackslash() {
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer();
        char next = 'a';
        int pointer = 5;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\a", buf.toString());
    }

    /**
     * Edge case: empty escapeChars string means no character can be escaped directly.
     * Every character should be escaped with a leading backslash.
     */
    @Test
    public void testEmptyEscapeCharsAlwaysPrependsBackslash() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'k';

        util.escape(escapeChars, buf, next, 0);

        assertEquals("\\k", buf.toString());
    }

    /**
     * Edge case: null escapeChars should result in a NullPointerException
     * because the implementation calls escapeChars.indexOf(...).
     */
    @Test(expected = NullPointerException.class)
    public void testNullEscapeCharsThrowsNPE() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'x', 0);
    }

    /**
     * Edge case: null StringBuffer should also cause a NullPointerException
     * when the method attempts to call buf.append(...).
     */
    @Test(expected = NullPointerException.class)
    public void testNullBufferThrowsNPE() {
        util.escape("abc", null, 'a', 0);
    }

    /**
     * Verify that the pointer argument does not influence the result.
     * The method implementation completely ignores it.
     */
    @Test
    public void testPointerIgnored() {
        String escapeChars = "pqr";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, 'p', 0);
        util.escape(escapeChars, buf2, 'p', 999);

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("p", buf1.toString());
    }

    /**
     * Test with a multi‑character escape set and a character that appears later
     * in the set. The correct character should be appended without a backslash.
     */
    @Test
    public void testEscapeWithMultipleCharacters() {
        String escapeChars = "0123456789ABCDEF";
        StringBuffer buf = new StringBuffer();
        char next = 'E';

        util.escape(escapeChars, buf, next, 0);

        assertEquals("E", buf.toString());
    }

    /**
     * Special case: escaping the backslash character itself.
     * If backslash is included in escapeChars, it should be appended directly.
     * Otherwise it should be escaped as "\\\\" (a backslash followed by another backslash).
     */
    @Test
    public void testEscapeWithBackslashCharacterInEscapeChars() {
        // backslash is part of the escape set
        String escapeCharsWithBackslash = "\\";
        StringBuffer buf1 = new StringBuffer();
        util.escape(escapeCharsWithBackslash, buf1, '\\', 0);
        assertEquals("\\", buf1.toString());

        // backslash not in the set – should be escaped
        String escapeCharsWithoutBackslash = "";
        StringBuffer buf2 = new StringBuffer();
        util.escape(escapeCharsWithoutBackslash, buf2, '\\', 0);
        assertEquals("\\\\", buf2.toString());
    }

    /**
     * Verify that Unicode characters are handled correctly.
     * If the Unicode character is listed in escapeChars, it is appended as‑is.
     */
    @Test
    public void testUnicodeCharacterEscaping() {
        String escapeChars = "\u2603"; // Snowman
        StringBuffer buf = new StringBuffer();
        char next = '\u2603';

        util.escape(escapeChars, buf, next, 0);
        assertEquals("\u2603", buf.toString());

        // Not listed – should be escaped
        StringBuffer buf2 = new StringBuffer();
        util.escape("", buf2, '\u2603', 0);
        assertEquals("\\\u2603", buf2.toString());
    }
}

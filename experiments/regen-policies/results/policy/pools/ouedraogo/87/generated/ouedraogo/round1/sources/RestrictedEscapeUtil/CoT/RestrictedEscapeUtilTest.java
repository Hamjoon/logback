package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Public methods extracted:
     * 1. void escape(String escapeChars, StringBuffer buf, char next, int pointer)
     */

    /**
     * Basic functionality: when the character to be escaped is present in the
     * escapeChars string the method should simply append that character.
     */
    @Test
    public void testEscapeCharInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer sb = new StringBuffer("pre");
        char next = 'b';
        int pointer = 0; // pointer is not used by the implementation

        util.escape(escapeChars, sb, next, pointer);

        assertEquals("preb", sb.toString());
    }

    /**
     * Basic functionality: when the character is NOT present in escapeChars the
     * method must prepend a back‑slash before the character.
     */
    @Test
    public void testEscapeCharNotInEscapeChars() {
        String escapeChars = "xyz";
        StringBuffer sb = new StringBuffer();
        char next = 'a';
        int pointer = 5;

        util.escape(escapeChars, sb, next, pointer);

        assertEquals("\\a", sb.toString());
    }

    /**
     * Edge case: empty escapeChars string – no character can be found, therefore
     * the method should always prepend a back‑slash.
     */
    @Test
    public void testEscapeWithEmptyEscapeChars() {
        String escapeChars = "";
        StringBuffer sb = new StringBuffer();
        char next = 'm';
        int pointer = 10;

        util.escape(escapeChars, sb, next, pointer);

        assertEquals("\\m", sb.toString());
    }

    /**
     * Edge case: the character to be escaped is a back‑slash itself.
     * If back‑slash is not listed in escapeChars, the result should be two back‑slashes.
     */
    @Test
    public void testEscapeBackslashCharNotInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer sb = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        util.escape(escapeChars, sb, next, pointer);

        assertEquals("\\\\", sb.toString()); // two back‑slashes
    }

    /**
     * Edge case: the character to be escaped is a back‑slash and it IS listed
     * in escapeChars – the method should append a single back‑slash.
     */
    @Test
    public void testEscapeBackslashCharInEscapeChars() {
        String escapeChars = "\\abc";
        StringBuffer sb = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        util.escape(escapeChars, sb, next, pointer);

        assertEquals("\\", sb.toString());
    }

    /**
     * Edge case: Unicode character handling – Unicode characters are treated
     * like any other char.
     */
    @Test
    public void testEscapeUnicodeChar() {
        String escapeChars = "λμν";
        StringBuffer sb = new StringBuffer();
        char next = 'μ';
        int pointer = 3;

        util.escape(escapeChars, sb, next, pointer);

        assertEquals("μ", sb.toString());
    }

    /**
     * Edge case: pointer argument is ignored – calling the method with different
     * pointer values must not affect the result.
     */
    @Test
    public void testEscapePointerIgnored() {
        String escapeChars = "xyz";
        StringBuffer sb1 = new StringBuffer();
        StringBuffer sb2 = new StringBuffer();

        util.escape(escapeChars, sb1, 'q', 0);
        util.escape(escapeChars, sb2, 'q', 9999);

        assertEquals(sb1.toString(), sb2.toString());
        assertEquals("\\q", sb1.toString());
    }

    /**
     * Exception handling: passing a null escapeChars should result in a
     * NullPointerException (String#indexOf throws NPE).
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullEscapeCharsThrowsNPE() {
        StringBuffer sb = new StringBuffer();
        util.escape(null, sb, 'a', 0);
    }

    /**
     * Exception handling: passing a null StringBuffer should result in a
     * NullPointerException when trying to append to it.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsNPE() {
        util.escape("abc", null, 'a', 0);
    }
}

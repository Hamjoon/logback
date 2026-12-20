package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Verify that when the character to be escaped is present in the escapeChars
     * string, only the character itself is appended to the buffer.
     */
    @Test
    public void testEscapeCharPresent() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'b';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("b", buf.toString());
    }

    /**
     * Verify that when the character is NOT present in the escapeChars string,
     * a back‑slash followed by the character is appended.
     */
    @Test
    public void testEscapeCharAbsent() {
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer();
        char next = 'b';
        util.escape(escapeChars, buf, next, 5);
        assertEquals("\\b", buf.toString());
    }

    /**
     * An empty escapeChars string means no character is considered escaped.
     */
    @Test
    public void testEmptyEscapeChars() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'c';
        util.escape(escapeChars, buf, next, 10);
        assertEquals("\\c", buf.toString());
    }

    /**
     * When the escapeChars string contains a back‑slash, escaping a back‑slash
     * should result in a single back‑slash (no extra escaping).
     */
    @Test
    public void testEscapeBackslashCharPresent() {
        String escapeChars = "\\";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\\", buf.toString());
    }

    /**
     * Verify that the method works correctly with a larger set of escape characters.
     */
    @Test
    public void testMultipleEscapeChars() {
        String escapeChars = "abcXYZ123";
        StringBuffer buf = new StringBuffer();
        char next = 'X';
        util.escape(escapeChars, buf, next, 2);
        assertEquals("X", buf.toString());

        // also test a character that is not in the set
        buf.setLength(0); // clear buffer
        next = '9';
        util.escape(escapeChars, buf, next, 2);
        assertEquals("\\9", buf.toString());
    }

    /**
     * The pointer argument is not used by the implementation; different values
     * must not affect the outcome.
     */
    @Test
    public void testPointerIsIgnored() {
        String escapeChars = "pqr";
        StringBuffer buf = new StringBuffer();
        char next = 'p';

        util.escape(escapeChars, buf, next, -1);
        assertEquals("p", buf.toString());

        buf.setLength(0);
        util.escape(escapeChars, buf, next, 999);
        assertEquals("p", buf.toString());
    }

    /**
     * Ensure that existing content in the buffer is preserved and the escaped
     * representation is appended.
     */
    @Test
    public void testBufferPrepopulated() {
        String escapeChars = "mn";
        StringBuffer buf = new StringBuffer("pre");
        char next = 'n';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("pren", buf.toString());

        buf = new StringBuffer("pre");
        next = 'z';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("pre\\z", buf.toString());
    }

    /**
     * Passing a null escapeChars should result in a NullPointerException,
     * because the implementation calls indexOf on the argument.
     */
    @Test(expected = NullPointerException.class)
    public void testNullEscapeChars() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'a', 0);
    }

    /**
     * Verify that the method correctly handles characters outside the ASCII range.
     */
    @Test
    public void testUnicodeCharacterEscaping() {
        String escapeChars = "\u2603\u00A9"; // snowman and copyright sign
        StringBuffer buf = new StringBuffer();

        // Character present in escapeChars
        char next = '\u2603';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\u2603", buf.toString());

        // Character not present
        buf.setLength(0);
        next = '\u20AC'; // Euro sign
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\\\u20AC", buf.toString());
    }
}

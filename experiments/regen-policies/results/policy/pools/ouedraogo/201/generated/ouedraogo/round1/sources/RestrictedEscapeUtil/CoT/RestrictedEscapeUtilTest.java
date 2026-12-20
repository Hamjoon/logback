package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link RestrictedEscapeUtil}.
 */
public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Verify that when the character to be escaped is present in the
     * {@code escapeChars} string, the method appends the character only
     * (no leading back‑slash).
     */
    @Test
    public void testEscapeCharInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'b';
        int pointer = 0; // value is irrelevant

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("prefixb", buf.toString());
    }

    /**
     * Verify that when the character is *not* present in {@code escapeChars},
     * a back‑slash is inserted before the character.
     */
    @Test
    public void testEscapeCharNotInEscapeChars() {
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer();
        char next = 'q';
        int pointer = 10;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\q", buf.toString());
    }

    /**
     * The back‑slash character itself can be part of the escape set.
     * When it is, the method should append a single back‑slash (no double‑escape).
     */
    @Test
    public void testBackslashInEscapeChars() {
        String escapeChars = "\\";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 5;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\", buf.toString());
    }

    /**
     * An empty {@code escapeChars} string means no character is considered escaped,
     * therefore the method must always prepend a back‑slash.
     */
    @Test
    public void testEmptyEscapeChars() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'A';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\A", buf.toString());
    }

    /**
     * Passing {@code null} for {@code escapeChars} should result in a
     * {@link NullPointerException} because the implementation calls
     * {@code escapeChars.indexOf(next)}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullEscapeCharsThrowsNPE() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'x', 0);
    }

    /**
     * Passing {@code null} for the {@code StringBuffer} argument must also
     * raise a {@link NullPointerException} when the method attempts to
     * {@code append} to it.
     */
    @Test(expected = NullPointerException.class)
    public void testNullBufferThrowsNPE() {
        util.escape("abc", null, 'a', 0);
    }

    /**
     * The {@code pointer} argument is not used by the current implementation.
     * This test confirms that varying the pointer value does not affect the result.
     */
    @Test
    public void testPointerIrrelevant() {
        String escapeChars = "mno";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, 'p', 0);   // pointer = 0
        util.escape(escapeChars, buf2, 'p', 999); // pointer = 999

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\p", buf1.toString());
    }

    /**
     * Ensure that the method works correctly when the buffer already contains data.
     */
    @Test
    public void testBufferWithExistingContent() {
        String escapeChars = "12";
        StringBuffer buf = new StringBuffer("already-");
        char next = '1';
        int pointer = 3;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("already-1", buf.toString());

        // now a character not in the escape set
        util.escape(escapeChars, buf, 'x', 4);
        assertEquals("already-1\\x", buf.toString());
    }

    /**
     * Test with a Unicode character that is part of the escape set.
     */
    @Test
    public void testUnicodeEscapeChar() {
        String escapeChars = "\u20AC"; // Euro sign
        StringBuffer buf = new StringBuffer();
        char next = '\u20AC';
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\u20AC", buf.toString());
    }

    /**
     * Test with a Unicode character that is *not* part of the escape set,
     * expecting a leading back‑slash.
     */
    @Test
    public void testUnicodeNonEscapeChar() {
        String escapeChars = "\u20AC";
        StringBuffer buf = new StringBuffer();
        char next = '\u00A3'; // Pound sign
        int pointer = 0;

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\\u00A3", buf.toString());
    }
}

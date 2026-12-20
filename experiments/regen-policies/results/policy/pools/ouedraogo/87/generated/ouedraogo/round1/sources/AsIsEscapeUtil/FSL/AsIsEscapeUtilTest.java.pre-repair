package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    /**
     * Verify that a fresh StringBuffer receives a backslash and the supplied character.
     */
    @Test
    public void testEscapeAppendsBackslashAndNextChar_EmptyBuffer() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, 'x', 0);

        assertEquals("\\x", buf.toString());
    }

    /**
     * Verify that existing content in the buffer is preserved and the escape sequence
     * is appended correctly.
     */
    @Test
    public void testEscapeAppendsBackslashAndNextChar_NonEmptyBuffer() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("pre-");

        util.escape(null, buf, 'y', 42);

        assertEquals("pre-\\y", buf.toString());
    }

    /**
     * The first argument (additionalEscapeChars) is ignored by the implementation.
     * Ensure that passing a non‑null, non‑empty string does not affect the result.
     */
    @Test
    public void testEscapeIgnoresAdditionalEscapeChars() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("abcXYZ", buf, 'z', 5);

        assertEquals("\\z", buf.toString());
    }

    /**
     * The pointer argument is also ignored. Different pointer values should produce the same output.
     */
    @Test
    public void testEscapeIgnoresPointer() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape("", buf1, 'p', -1);
        util.escape("", buf2, 'p', 9999);

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\p", buf1.toString());
    }

    /**
     * Exercise a variety of characters for the 'next' parameter,
     * including whitespace, punctuation, Unicode, and the backslash itself.
     */
    @Test
    public void testEscapeWithVariousNextChars() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        char[] testChars = {
                'a',                     // simple letter
                ' ',                     // space
                '\t',                    // tab
                '\n',                    // newline (will be stored as literal '\n')
                '\\',                    // backslash itself
                '\"',                    // double quote
                '\u20AC',                // Euro sign (Unicode)
                '\u00A9'                 // Copyright sign
        };

        for (char c : testChars) {
            StringBuffer buf = new StringBuffer();
            util.escape("", buf, c, 0);
            // Expected string is backslash followed by the character itself
            String expected = "\\" + c;
            assertEquals("Failed for character: " + Integer.toHexString(c), expected, buf.toString());
        }
    }

    /**
     * Passing a null StringBuffer should result in a NullPointerException,
     * because the implementation unconditionally calls buf.append(...).
     */
    @Test
    public void testEscapeWithNullBufferThrowsNPE() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        try {
            util.escape("", null, 'x', 0);
            fail("Expected NullPointerException when buffer is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /**
     * Verify that the method works correctly when the additionalEscapeChars argument is null.
     */
    @Test
    public void testEscapeWithNullAdditionalEscapeChars() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape(null, buf, 'm', 10);

        assertEquals("\\m", buf.toString());
    }

    /**
     * Multiple sequential calls should accumulate correctly.
     */
    @Test
    public void testMultipleEscapesAccumulate() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("start");

        util.escape("", buf, '1', 0);
        util.escape("", buf, '2', 0);
        util.escape("", buf, '3', 0);

        assertEquals("start\\1\\2\\3", buf.toString());
    }

    /**
     * The implementation should not modify the provided additionalEscapeChars string.
     * This test confirms immutability by checking the string after the call.
     */
    @Test
    public void testAdditionalEscapeCharsIsUnchanged() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        String additional = "abc";
        StringBuffer buf = new StringBuffer();

        util.escape(additional, buf, 'q', 0);

        assertEquals("abc", additional); // original string must stay the same
        assertEquals("\\q", buf.toString());
    }
}

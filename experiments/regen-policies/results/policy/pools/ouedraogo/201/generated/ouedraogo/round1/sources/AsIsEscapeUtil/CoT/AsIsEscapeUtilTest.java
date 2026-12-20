package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    /**
     * The only public method of AsIsEscapeUtil is:
     *   void escape(String escapeChars, StringBuffer buf, char next, int pointer)
     */

    /**
     * Basic functionality test – the method must prepend a back‑slash
     * and then the supplied {@code next} character to the supplied buffer.
     */
    @Test
    public void testEscapeAppendsBackslashAndChar() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer("original");
        util.escape("any", sb, 'X', 5);
        assertEquals("original\\X", sb.toString());
    }

    /**
     * The {@code escapeChars} argument is not used by the implementation.
     * Passing {@code null} should therefore have no effect and must not
     * throw an exception.
     */
    @Test
    public void testEscapeIgnoresEscapeCharsParameter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape(null, sb, 'a', 0);
        assertEquals("\\a", sb.toString());

        sb.setLength(0);
        util.escape("someChars", sb, 'b', 10);
        assertEquals("\\b", sb.toString());
    }

    /**
     * When the buffer is empty the method should still correctly prepend
     * the back‑slash and the character.
     */
    @Test
    public void testEscapeWithEmptyStringBuffer() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer empty = new StringBuffer();
        util.escape("", empty, 'Z', -1);
        assertEquals("\\Z", empty.toString());
    }

    /**
     * Multiple successive calls must accumulate the expected pattern.
     */
    @Test
    public void testEscapeMultipleCallsAccumulatesCorrectly() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape("", sb, '1', 0);
        util.escape("", sb, '2', 1);
        util.escape("", sb, '3', 2);
        assertEquals("\\1\\2\\3", sb.toString());
    }

    /**
     * Verify that a variety of characters are handled correctly,
     * including whitespace, back‑slash, and non‑ASCII Unicode.
     */
    @Test
    public void testEscapeWithVariousNextChars() {
        IEscapeUtil util = new AsIsEscapeUtil();

        char[] testChars = new char[] {
                ' ',        // space
                '\\',       // backslash
                '\n',       // newline
                '\t',       // tab
                '\u00A9',   // copyright sign
                '\u20AC'    // euro sign
        };

        for (char c : testChars) {
            StringBuffer sb = new StringBuffer();
            util.escape("", sb, c, 0);
            // The buffer should contain exactly a backslash followed by the character.
            assertEquals(2, sb.length());
            assertEquals('\\', sb.charAt(0));
            assertEquals(c, sb.charAt(1));
        }
    }

    /**
     * The implementation does not guard against a {@code null} buffer.
     * Passing {@code null} must therefore result in a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsNPE() {
        IEscapeUtil util = new AsIsEscapeUtil();
        util.escape("", null, 'x', 0);
    }

    /**
     * The {@code pointer} argument is ignored. Supplying extreme values
     * must not affect the result.
     */
    @Test
    public void testEscapeIgnoresPointerParameter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();
        util.escape("", sb, 'A', Integer.MIN_VALUE);
        util.escape("", sb, 'B', Integer.MAX_VALUE);
        assertEquals("\\A\\B", sb.toString());
    }
}

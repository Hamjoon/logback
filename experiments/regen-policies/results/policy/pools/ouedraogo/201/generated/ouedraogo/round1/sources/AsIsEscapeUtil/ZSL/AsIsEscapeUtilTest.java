package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    /**
     * Verify that the escape method always prepends a back‑slash and then
     * the supplied {@code next} character, irrespective of the other
     * arguments.
     */
    @Test
    public void testEscapeAppendsBackslashAndNextChar() {
        IEscapeUtil esc = new AsIsEscapeUtil();

        StringBuffer buf = new StringBuffer();
        esc.escape("any", buf, 'x', 0);

        assertEquals("\\x", buf.toString());
    }

    /**
     * Ensure that existing content in the buffer is preserved and the
     * escape sequence is appended at the end.
     */
    @Test
    public void testEscapeWithPrepopulatedBuffer() {
        IEscapeUtil esc = new AsIsEscapeUtil();

        StringBuffer buf = new StringBuffer("prefix");
        esc.escape("", buf, 'Y', 123);

        assertEquals("prefix\\Y", buf.toString());
    }

    /**
     * Run the method with a variety of characters, including whitespace,
     * control characters, Unicode symbols and the back‑slash itself.
     * The result must always be a back‑slash followed by the original character.
     */
    @Test
    public void testEscapeWithVariousNextCharacters() {
        IEscapeUtil esc = new AsIsEscapeUtil();

        char[] testChars = {
                'a',            // simple lower case
                'Z',            // upper case
                ' ',            // space
                '\t',           // tab
                '\n',           // newline
                '\\',           // back‑slash itself
                '\u20AC',       // Euro sign (Unicode)
                '\u00A9'        // © symbol
        };

        for (char c : testChars) {
            StringBuffer buf = new StringBuffer();
            esc.escape("ignored", buf, c, -1);
            String expected = "\\" + c;
            assertEquals("Failed for character: " + Integer.toHexString(c), expected, buf.toString());
        }
    }

    /**
     * Verify that the method does not depend on {@code additionalEscapeChars}
     * or {@code pointer}. Supplying different values must not change the output.
     */
    @Test
    public void testEscapeIgnoresEscapeCharsAndPointer() {
        IEscapeUtil esc = new AsIsEscapeUtil();

        String[] escapeVariants = { null, "", "abc", "\\", " \t\n" };
        int[] pointerVariants = { -10, 0, 5, 999 };

        for (String escChars : escapeVariants) {
            for (int ptr : pointerVariants) {
                StringBuffer buf = new StringBuffer();
                esc.escape(escChars, buf, 'Q', ptr);
                assertEquals("\\Q", buf.toString());
            }
        }
    }

    /**
     * Passing {@code null} for {@code additionalEscapeChars} should not throw
     * an exception because the implementation never dereferences it.
     */
    @Test
    public void testEscapeWithNullEscapeChars() {
        IEscapeUtil esc = new AsIsEscapeUtil();

        StringBuffer buf = new StringBuffer();
        // No exception expected
        esc.escape(null, buf, 'N', 0);

        assertEquals("\\N", buf.toString());
    }

    /**
     * Confirm that multiple successive calls continue to append correctly,
     * demonstrating that the method does not reset or truncate the buffer.
     */
    @Test
    public void testMultipleEscapesAppendSequentially() {
        IEscapeUtil esc = new AsIsEscapeUtil();

        StringBuffer buf = new StringBuffer();
        esc.escape("", buf, '1', 0);
        esc.escape("", buf, '2', 0);
        esc.escape("", buf, '3', 0);

        assertEquals("\\1\\2\\3", buf.toString());
    }
}

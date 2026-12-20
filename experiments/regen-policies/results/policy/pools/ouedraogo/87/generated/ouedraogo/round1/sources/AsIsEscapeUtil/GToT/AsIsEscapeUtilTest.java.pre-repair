package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    private final AsIsEscapeUtil util = new AsIsEscapeUtil();

    /** Basic functionality – empty buffer, normal character */
    @Test
    public void testEscapeAppendsBackslashAndChar() {
        StringBuffer sb = new StringBuffer();
        util.escape("any", sb, 'x', 0);
        assertEquals("\\x", sb.toString());
    }

    /** Buffer already contains data – method should append */
    @Test
    public void testEscapeAppendsToExistingContent() {
        StringBuffer sb = new StringBuffer("pre");
        util.escape("ignore", sb, 'y', 5);
        assertEquals("pre\\y", sb.toString());
    }

    /** `escapeChars` may be null – it is ignored */
    @Test
    public void testEscapeWithNullEscapeChars() {
        StringBuffer sb = new StringBuffer();
        util.escape(null, sb, 'z', 10);
        assertEquals("\\z", sb.toString());
    }

    /** Various `next` characters, including special and Unicode */
    @Test
    public void testEscapeWithVariousNextCharacters() {
        char[] specials = { '\\', '\n', '\r', '\t', '\u2603' }; // backslash, newline, carriage‑return, tab, snowman
        for (char ch : specials) {
            StringBuffer sb = new StringBuffer();
            util.escape("", sb, ch, 0);
            // The buffer should contain a backslash followed by the exact character
            assertEquals(2, sb.length());
            assertEquals('\\', sb.charAt(0));
            assertEquals(ch, sb.charAt(1));
        }
    }

    /** The `pointer` argument is ignored – try several values */
    @Test
    public void testEscapeIgnoresPointer() {
        StringBuffer sb = new StringBuffer();
        util.escape("", sb, 'a', -1);
        util.escape("", sb, 'b', 0);
        util.escape("", sb, 'c', 12345);
        assertEquals("\\a\\b\\c", sb.toString());
    }

    /** Passing a null StringBuffer must result in NullPointerException */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsException() {
        util.escape("", null, 'x', 0);
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    /**
     * Verify that the escape method always prepends a back‑slash and then the
     * supplied {@code next} character, regardless of the other arguments.
     */
    @Test
    public void testEscapeAppendsBackslashAndNextChar() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("prefix");

        util.escape("any", buf, 'X', 0);
        assertEquals("prefix\\X", buf.toString());

        // call again with a different character
        util.escape("", buf, 'y', 10);
        assertEquals("prefix\\X\\y", buf.toString());
    }

    /**
     * The {@code escapeChars} argument is ignored – the method must behave the same
     * when it is null, empty, or contains several characters.
     */
    @Test
    public void testEscapeIgnoresEscapeCharsArgument() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        StringBuffer buf1 = new StringBuffer();
        util.escape(null, buf1, 'a', 5);
        assertEquals("\\a", buf1.toString());

        StringBuffer buf2 = new StringBuffer();
        util.escape("", buf2, 'b', 5);
        assertEquals("\\b", buf2.toString());

        StringBuffer buf3 = new StringBuffer();
        util.escape("xyz", buf3, 'c', 5);
        assertEquals("\\c", buf3.toString());
    }

    /**
     * The {@code pointer} argument is also ignored – different values must not affect
     * the result.
     */
    @Test
    public void testEscapeIgnoresPointerArgument() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        StringBuffer buf = new StringBuffer();
        util.escape("e", buf, 'd', -1);
        assertEquals("\\d", buf.toString());

        util.escape("e", buf, 'e', 0);
        assertEquals("\\d\\e", buf.toString());

        util.escape("e", buf, 'f', 999);
        assertEquals("\\d\\e\\f", buf.toString());
    }

    /**
     * Ensure that the method works with Unicode and other special characters.
     */
    @Test
    public void testEscapeWithUnicodeAndSpecialChars() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\u00A9', 0); // ©
        util.escape("", buf, '\n', 0);    // newline
        util.escape("", buf, '\t', 0);    // tab
        util.escape("", buf, '\\', 0);    // backslash itself

        // The buffer should contain a back‑slash before each character.
        assertEquals("\\\u00A9\\\n\\\t\\\\", buf.toString());
    }

    /**
     * Multiple successive calls should keep appending correctly.
     */
    @Test
    public void testEscapeMultipleCallsAccumulate() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        char[] chars = {'a', 'b', 'c', '1', '2', '3'};
        for (char ch : chars) {
            util.escape("ignore", buf, ch, 0);
        }

        assertEquals("\\a\\b\\c\\1\\2\\3", buf.toString());
    }

    /**
     * Passing a {@code null} StringBuffer should result in a NullPointerException,
     * because the implementation dereferences the buffer without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsNPE() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        util.escape("", null, 'x', 0);
    }

    /**
     * Verify that the original content of the buffer is preserved and only the
     * expected suffix is added.
     */
    @Test
    public void testEscapePreservesExistingBufferContent() {
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("alreadyHere");

        util.escape("", buf, 'Z', 123);
        assertEquals("alreadyHere\\Z", buf.toString());
    }
}

package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    private final AsIsEscapeUtil util = new AsIsEscapeUtil();

    /**
     * Verify that when the buffer is empty the method appends exactly a backslash
     * followed by the supplied {@code next} character.
     */
    @Test
    public void escape_AppendsBackslashAndNextChar_ToEmptyBuffer() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'x', 0);
        assertEquals("\\x", buf.toString());
    }

    /**
     * Verify that existing buffer content is preserved and the escape sequence
     * is appended at the end.
     */
    @Test
    public void escape_AppendsAfterExistingContent() {
        StringBuffer buf = new StringBuffer("prefix-");
        util.escape("ignored", buf, 'y', 123);
        assertEquals("prefix-\\y", buf.toString());
    }

    /**
     * Supply a variety of characters for {@code next} and ensure each is
     * correctly appended after a backslash.
     */
    @Test
    public void escape_HandlesVariousNextCharacters() {
        char[] testChars = {
                'a', 'Z', '0', '\\', '"', '\'', '\n', '\t', '\u20AC' // Euro sign
        };
        for (char c : testChars) {
            StringBuffer buf = new StringBuffer();
            util.escape("", buf, c, -1);
            assertEquals("Unexpected result for char: " + c,
                    "\\" + c, buf.toString());
        }
    }

    /**
     * The {@code escapeChars} argument is deliberately ignored by the implementation.
     * This test confirms that passing different strings does not affect the outcome.
     */
    @Test
    public void escape_IgnoresEscapeCharsParameter() {
        String[] escapeVariants = {null, "", "abc", "\\", "some\\complex\\string"};
        for (String esc : escapeVariants) {
            StringBuffer buf = new StringBuffer();
            util.escape(esc, buf, 'z', 42);
            assertEquals("\\" + 'z', buf.toString());
        }
    }

    /**
     * The {@code pointer} argument is also ignored. Vary it to ensure it has no impact.
     */
    @Test
    public void escape_IgnoresPointerParameter() {
        int[] pointers = {0, -1, 5, 9999, Integer.MAX_VALUE};
        for (int p : pointers) {
            StringBuffer buf = new StringBuffer();
            util.escape("ignored", buf, 'k', p);
            assertEquals("\\k", buf.toString());
        }
    }

    /**
     * When the buffer argument is {@code null} the implementation will throw a
     * {@link NullPointerException}. This behaviour is verified.
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullBuffer_ThrowsNPE() {
        util.escape("any", null, 'm', 0);
    }

    /**
     * Multiple successive calls should keep appending correctly.
     */
    @Test
    public void escape_MultipleCallsAccumulateResult() {
        StringBuffer buf = new StringBuffer("start");
        util.escape("x", buf, '1', 0);
        util.escape("y", buf, '2', 1);
        util.escape("z", buf, '3', 2);
        assertEquals("start\\1\\2\\3", buf.toString());
    }
}

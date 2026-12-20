package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    private final IEscapeUtil util = new AsIsEscapeUtil();

    /**
     * Verify the normal behaviour: the escape character is reinstated
     * (a back‑slash) followed by the supplied {@code next} character.
     */
    @Test
    public void escape_AppendsBackslashAndNextChar() {
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'x';
        util.escape(null, buf, next, 0);
        assertThat(buf.toString(), is("prefix\\x"));
    }

    /**
     * The method must ignore {@code additionalEscapeChars} completely.
     * Supplying a non‑empty string should not affect the result.
     */
    @Test
    public void escape_IgnoresAdditionalEscapeChars() {
        StringBuffer buf = new StringBuffer();
        util.escape("abc", buf, 'y', 5);
        assertThat(buf.toString(), is("\\y"));
    }

    /**
     * The {@code pointer} argument is also ignored.  Test with a variety of
     * values, including negative and very large numbers.
     */
    @Test
    public void escape_IgnoresPointerParameter() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'z', -1);
        util.escape("", buf, 'z', Integer.MAX_VALUE);
        assertThat(buf.toString(), is("\\z\\z"));
    }

    /**
     * Verify that characters that are themselves back‑slashes are handled
     * correctly – the method always adds a leading back‑slash, so a double
     * back‑slash is produced.
     */
    @Test
    public void escape_WithBackslashNextCharProducesDoubleBackslash() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 0);
        assertThat(buf.toString(), is("\\\\"));
    }

    /**
     * Unicode characters should be appended unchanged after the reinstated
     * escape character.
     */
    @Test
    public void escape_WithUnicodeCharacter() {
        StringBuffer buf = new StringBuffer();
        char next = '\u20AC'; // Euro sign
        util.escape("", buf, next, 0);
        assertThat(buf.toString(), is("\\\u20AC"));
    }

    /**
     * Passing a {@code null} {@link StringBuffer} must result in a
     * {@link NullPointerException}. This documents the current contract
     * (no defensive null‑check inside the implementation).
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullStringBufferThrowsNPE() {
        util.escape("", null, 'a', 0);
    }

    /**
     * An empty {@code StringBuffer} should simply receive the two characters.
     */
    @Test
    public void escape_EmptyBuffer() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'b', 0);
        assertThat(buf.length(), is(2));
        assertThat(buf.charAt(0), is('\\'));
        assertThat(buf.charAt(1), is('b'));
    }

    /**
     * Multiple successive calls must accumulate correctly.
     */
    @Test
    public void escape_MultipleCallsAccumulate() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '1', 0);
        util.escape("", buf, '2', 0);
        util.escape("", buf, '3', 0);
        assertThat(buf.toString(), is("\\1\\2\\3"));
    }
}

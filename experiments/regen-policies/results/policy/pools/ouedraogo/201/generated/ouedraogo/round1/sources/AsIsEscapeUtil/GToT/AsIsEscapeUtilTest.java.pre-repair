package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test suite for {@link AsIsEscapeUtil}.
 *
 * The class under test implements {@link IEscapeUtil} and its {@code escape}
 * method simply reinstates a back‑slash (the escape character) and the
 * supplied {@code next} character into the provided {@link StringBuffer}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic expected behaviour</li>
 *   <li>handling of {@code null} for the {@code escapeChars} argument</li>
 *   <li>different values for {@code next} (regular, special and Unicode chars)</li>
 *   <li>preservation of existing buffer content</li>
 *   <li>edge cases such as an empty buffer and a {@code null} buffer (NPE)</li>
 *   <li>the fact that {@code pointer} and {@code escapeChars} are ignored</li>
 * </ul>
 */
public class AsIsEscapeUtilTest {

    /**
     * Helper to create a fresh instance of the utility under test.
     */
    private IEscapeUtil createUtil() {
        return new AsIsEscapeUtil();
    }

    /**
     * Verify that the method appends a back‑slash followed by the supplied
     * {@code next} character, leaving the rest of the buffer unchanged.
     */
    @Test
    public void testEscapeAppendsBackslashAndChar() {
        IEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("prefix");
        util.escape("any", buf, 'X', 5);
        assertEquals("prefix\\X", buf.toString());
    }

    /**
     * The {@code escapeChars} argument is not used by the implementation.
     * Passing {@code null} must not cause a failure.
     */
    @Test
    public void testEscapeWithNullEscapeChars() {
        IEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'a', 0);
        assertEquals("\\a", buf.toString());
    }

    /**
     * When the buffer is initially empty the method should simply produce
     * the back‑slash and the character.
     */
    @Test
    public void testEscapeWithEmptyBuffer() {
        IEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'Z', 123);
        assertEquals("\\Z", buf.toString());
    }

    /**
     * Verify that special characters (e.g., newline, tab, back‑slash) are
     * correctly appended after the escape back‑slash.
     */
    @Test
    public void testEscapeWithSpecialCharacters() {
        IEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, '\n', 0);
        assertEquals("\\\n", buf.toString());

        buf.setLength(0); // reset buffer
        util.escape("", buf, '\t', 0);
        assertEquals("\\\t", buf.toString());

        buf.setLength(0);
        util.escape("", buf, '\\', 0);
        assertEquals("\\\\", buf.toString());
    }

    /**
     * Unicode characters should be handled exactly like any other character.
     */
    @Test
    public void testEscapeWithUnicodeCharacter() {
        IEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("unicode:");
        util.escape("", buf, '\u2603', 42); // Snowman character
        assertEquals("unicode:\\\u2603", buf.toString());
    }

    /**
     * The {@code pointer} argument is ignored; passing different values must
     * not affect the result.
     */
    @Test
    public void testEscapeIgnoresPointer() {
        IEscapeUtil util = createUtil();
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape("", buf1, 'A', -1);
        util.escape("", buf2, 'A', 9999);

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\A", buf1.toString());
    }

    /**
     * Passing a {@code null} {@link StringBuffer} should result in a
     * {@link NullPointerException} because the implementation unconditionally
     * invokes {@code append} on it.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeNullBufferThrowsException() {
        IEscapeUtil util = createUtil();
        util.escape("", null, 'X', 0);
    }
}

package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link AsIsEscapeUtil}.
 *
 * The class implements {@link IEscapeUtil} and its {@code escape} method
 * simply reinstates the escape character (a back‑slash) and the next character
 * into the supplied {@link StringBuffer}.  The other parameters are ignored.
 *
 * The test suite covers:
 * <ul>
 *   <li>basic functionality (appending back‑slash and the next char)</li>
 *   <li>behaviour with pre‑populated buffers</li>
 *   <li>that {@code escapeChars} and {@code pointer} are truly ignored</li>
 *   <li>handling of special / Unicode characters</li>
 *   <li>edge cases such as {@code null} arguments and negative pointer values</li>
 * </ul>
 */
public class AsIsEscapeUtilTest {

    /**
     * Extracted public methods of {@link AsIsEscapeUtil}:
     * <pre>
     * public void escape(String escapeChars, StringBuffer buf, char next, int pointer)
     * </pre>
     */

    // -------------------------------------------------------------------------
    // Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testEscapeAppendsBackslashAndNextChar_toEmptyBuffer() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        util.escape("any", sb, 'x', 0);

        assertEquals("\\x", sb.toString());
    }

    @Test
    public void testEscapeAppendsBackslashAndNextChar_toExistingBuffer() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer("pre");

        util.escape("ignored", sb, 'y', 123);

        assertEquals("pre\\y", sb.toString());
    }

    @Test
    public void testEscapeIgnoresEscapeCharsParameter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        // Pass null as escapeChars – method should still work because the param is unused
        util.escape(null, sb, 'z', 42);

        assertEquals("\\z", sb.toString());
    }

    @Test
    public void testEscapeIgnoresPointerParameter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        // Use a negative pointer – it must not affect the result
        util.escape("abc", sb, 'a', -1);
        assertEquals("\\a", sb.toString());

        // Use a large pointer – still ignored
        sb.setLength(0);
        util.escape("abc", sb, 'b', Integer.MAX_VALUE);
        assertEquals("\\b", sb.toString());
    }

    // -------------------------------------------------------------------------
    // Edge‑case character tests
    // -------------------------------------------------------------------------

    @Test
    public void testEscapeWithNewlineCharacter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        util.escape("", sb, '\n', 0);

        assertEquals("\\\n", sb.toString());
    }

    @Test
    public void testEscapeWithBackslashCharacter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        util.escape("", sb, '\\', 0);

        // Expected: first backslash added by the method, second is the 'next' char
        assertEquals("\\\\", sb.toString());
    }

    @Test
    public void testEscapeWithUnicodeCharacter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        char copyright = '\u00A9'; // ©
        util.escape("", sb, copyright, 0);

        assertEquals("\\" + copyright, sb.toString());
    }

    // -------------------------------------------------------------------------
    // Null handling / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullStringBufferThrowsNPE() {
        IEscapeUtil util = new AsIsEscapeUtil();

        // This should throw NullPointerException because the method dereferences buf
        util.escape("abc", null, 'x', 0);
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // -------------------------------------------------------------------------

    @Test
    public void testEscapeResultMatchesPattern() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer sb = new StringBuffer();

        util.escape("ignore", sb, 'Q', 5);

        // The result must start with a backslash followed by the exact character supplied.
        assertThat(sb.toString(), Matchers.matchesPattern("^\\\\Q$"));
    }
}

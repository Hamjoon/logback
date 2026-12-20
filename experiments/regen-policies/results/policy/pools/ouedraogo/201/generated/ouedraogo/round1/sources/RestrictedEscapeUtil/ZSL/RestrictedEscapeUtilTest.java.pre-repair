package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link RestrictedEscapeUtil}.
 *
 * The class under test implements a very small escape logic:
 * <ul>
 *   <li>If the character {@code next} is present in the supplied {@code escapeChars}
 *       string, the character is appended to the buffer unchanged.</li>
 *   <li>Otherwise a back‑slash followed by the character is appended.</li>
 * </ul>
 *
 * The {@code pointer} argument is deliberately ignored – the tests verify that
 * different values for it do not influence the outcome.
 */
public class RestrictedEscapeUtilTest {

    private final IEscapeUtil escapeUtil = new RestrictedEscapeUtil();

    /**
     * When the character to be escaped is listed in {@code escapeChars},
     * the method should append the character itself without a leading back‑slash.
     */
    @Test
    public void testEscapeCharIsInEscapeChars_AppendsOnlyChar() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer("prefix-");
        char next = 'b';
        int pointer = 42; // arbitrary, not used by implementation

        escapeUtil.escape(escapeChars, buf, next, pointer);

        assertEquals("prefix-b", buf.toString());
    }

    /**
     * When the character is NOT listed in {@code escapeChars},
     * the method must prepend a back‑slash before appending the character.
     */
    @Test
    public void testEscapeCharNotInEscapeChars_AppendsBackslashAndChar() {
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer();
        char next = 'm';
        int pointer = 0;

        escapeUtil.escape(escapeChars, buf, next, pointer);

        assertEquals("\\m", buf.toString());
    }

    /**
     * An empty {@code escapeChars} string means no character is considered
     * escapable, therefore every character should be escaped with a back‑slash.
     */
    @Test
    public void testEmptyEscapeChars_EscapesEveryChar() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = '!';
        int pointer = 7;

        escapeUtil.escape(escapeChars, buf, next, pointer);

        assertEquals("\\!", buf.toString());
    }

    /**
     * Verify that the method works correctly with special characters such as
     * back‑slash itself and newline.
     */
    @Test
    public void testSpecialCharactersHandling() {
        // back‑slash is NOT in the escape list → should be escaped as \\\
        String escapeChars = "ab";
        StringBuffer buf = new StringBuffer();
        char backslash = '\\';
        escapeUtil.escape(escapeChars, buf, backslash, 0);
        assertEquals("\\\\", buf.toString());

        // newline not in the list → should become \n (back‑slash + newline)
        buf.setLength(0);
        char newline = '\n';
        escapeUtil.escape(escapeChars, buf, newline, 0);
        assertEquals("\\\n", buf.toString());

        // character 'a' is in the list → should be appended without back‑slash
        buf.setLength(0);
        char a = 'a';
        escapeUtil.escape(escapeChars, buf, a, 0);
        assertEquals("a", buf.toString());
    }

    /**
     * The {@code pointer} argument is ignored; different values must not affect
     * the result. This test runs the method with several distinct pointer values.
     */
    @Test
    public void testPointerIsIgnored() {
        String escapeChars = "q";
        char next = 'x'; // not in escapeChars → should be escaped
        StringBuffer buf = new StringBuffer();

        for (int pointer = -10; pointer <= 10; pointer++) {
            buf.setLength(0);
            escapeUtil.escape(escapeChars, buf, next, pointer);
            assertEquals("\\x", buf.toString());
        }
    }

    /**
     * Passing {@code null} for {@code escapeChars} should result in a
     * {@link NullPointerException} because the implementation calls
     * {@code escapeChars.indexOf(...)} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testNullEscapeCharsThrowsNPE() {
        escapeUtil.escape(null, new StringBuffer(), 'a', 0);
    }

    /**
     * Passing {@code null} for {@code buf} must also throw a
     * {@link NullPointerException} as the method attempts to invoke
     * {@code buf.append(...)}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullBufferThrowsNPE() {
        escapeUtil.escape("abc", null, 'a', 0);
    }

    /**
     * Verify that the method does not modify the input {@code escapeChars}
     * string (strings are immutable, but the test ensures we never reuse a mutable
     * buffer that could be altered).
     */
    @Test
    public void testEscapeCharsStringRemainsUnchanged() {
        String escapeChars = "123";
        String original = escapeChars;
        StringBuffer buf = new StringBuffer();
        escapeUtil.escape(escapeChars, buf, '4', 0);
        // The original reference must still point to the same value.
        assertSame("Escape chars string should remain unchanged", original, escapeChars);
    }

    /**
     * Ensure that multiple successive calls correctly accumulate results.
     */
    @Test
    public void testMultipleCallsAccumulateInBuffer() {
        String escapeChars = "xy";
        StringBuffer buf = new StringBuffer();

        // first call: char not in list → escaped
        escapeUtil.escape(escapeChars, buf, 'a', 0);
        // second call: char in list → raw
        escapeUtil.escape(escapeChars, buf, 'x', 1);
        // third call: again not in list
        escapeUtil.escape(escapeChars, buf, 'z', 2);

        assertEquals("\\a" + "x" + "\\z", buf.toString());
    }

    /**
     * Using a {@code StringBuffer} that already contains content should preserve
     * the existing data and only append the new escaped representation.
     */
    @Test
    public void testBufferWithExistingContent() {
        String escapeChars = "!";
        StringBuffer buf = new StringBuffer("already-");
        char next = '!'; // in escapeChars → no back‑slash
        escapeUtil.escape(escapeChars, buf, next, 5);
        assertEquals("already-!", buf.toString());

        // Append a character not in the list
        escapeUtil.escape(escapeChars, buf, '?', 6);
        assertEquals("already-!\\?", buf.toString());
    }
}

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
 * The {@code escape} method is deliberately simple: it always prefixes the
 * next character with a back‑slash, irrespective of the supplied
 * {@code escapeChars} or {@code pointer}.  These tests verify that contract
 * across a variety of inputs, including edge cases such as Unicode characters,
 * pre‑populated buffers and null arguments.
 */
public class AsIsEscapeUtilTest {

    /**
     * Helper to invoke the escape method with the provided arguments.
     */
    private void invokeEscape(IEscapeUtil util, String escapeChars, StringBuffer buf,
                              char next, int pointer) {
        util.escape(escapeChars, buf, next, pointer);
    }

    @Test
    public void testBasicEscapeAppendsBackslashAndChar() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        invokeEscape(util, "", buf, 'a', 0);
        assertEquals("\\a", buf.toString());

        // Subsequent calls should continue appending
        invokeEscape(util, "", buf, 'b', 1);
        assertEquals("\\a\\b", buf.toString());
    }

    @Test
    public void testEscapeIgnoresAdditionalEscapeChars() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Provide a non‑empty escapeChars string; it must not influence output
        invokeEscape(util, "xyz", buf, 'x', 5);
        assertEquals("\\x", buf.toString());

        // Different escapeChars on subsequent call
        invokeEscape(util, "12345", buf, '1', 10);
        assertEquals("\\x\\1", buf.toString());
    }

    @Test
    public void testEscapeIgnoresPointerValue() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Pointer values are arbitrary; they should not affect result
        invokeEscape(util, null, buf, 'c', -1);
        assertEquals("\\c", buf.toString());

        invokeEscape(util, null, buf, 'd', 999);
        assertEquals("\\c\\d", buf.toString());
    }

    @Test
    public void testEscapeWithPrepopulatedBuffer() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("prefix-");

        invokeEscape(util, "", buf, 'e', 0);
        assertEquals("prefix-\\e", buf.toString());

        // Ensure subsequent appends continue correctly
        invokeEscape(util, "", buf, 'f', 0);
        assertEquals("prefix-\\e\\f", buf.toString());
    }

    @Test
    public void testEscapeWhenNextCharIsBackslash() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Next character itself is a backslash
        invokeEscape(util, "", buf, '\\', 0);
        // Expected result: two backslashes (the literal backslash added by the method
        // plus the next character which is also a backslash)
        assertEquals("\\\\", buf.toString());
    }

    @Test
    public void testEscapeWithUnicodeCharacter() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Use a Unicode character beyond the BMP (e.g., emoji)
        char unicodeChar = '\uD83D'; // High surrogate of 😀 (the full char needs a pair,
                                    // but we test a single char handling)
        invokeEscape(util, "", buf, unicodeChar, 0);
        assertEquals("\\" + unicodeChar, buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testEscapeThrowsNPEWhenBufferIsNull() {
        IEscapeUtil util = new AsIsEscapeUtil();

        // Passing null for the StringBuffer should result in a NullPointerException
        // because the implementation unconditionally calls buf.append(...)
        invokeEscape(util, "", null, 'z', 0);
    }

    @Test
    public void testMultipleInvocationsPreserveStateIndependently() {
        IEscapeUtil util = new AsIsEscapeUtil();

        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer("start-");

        invokeEscape(util, "ignored", buf1, '1', 0);
        invokeEscape(util, "ignored", buf2, '2', 0);

        assertEquals("\\1", buf1.toString());
        assertEquals("start-\\2", buf2.toString());

        // Further invocations should not cross‑contaminate buffers
        invokeEscape(util, "", buf1, '3', 0);
        invokeEscape(util, "", buf2, '4', 0);

        assertEquals("\\1\\3", buf1.toString());
        assertEquals("start-\\2\\4", buf2.toString());
    }

    @Test
    public void testEscapeDoesNotModifyEscapeCharsString() {
        IEscapeUtil util = new AsIsEscapeUtil();
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();

        // The method does not alter the escapeChars argument; ensure it stays unchanged
        invokeEscape(util, escapeChars, buf, 'x', 0);
        assertEquals("abc", escapeChars);
        assertEquals("\\x", buf.toString());
    }

    @Test
    public void testEscapeWithEmptyStringBufferAndEmptyEscapeChars() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Both escapeChars and buffer are empty; only backslash and next char should appear
        invokeEscape(util, "", buf, 'y', 0);
        assertEquals("\\y", buf.toString());
    }

    @Test
    public void testEscapeWithLargePointerValues() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Very large positive and negative pointer values should not affect output
        invokeEscape(util, "", buf, 'p', Integer.MAX_VALUE);
        invokeEscape(util, "", buf, 'q', Integer.MIN_VALUE);
        assertEquals("\\p\\q", buf.toString());
    }
}

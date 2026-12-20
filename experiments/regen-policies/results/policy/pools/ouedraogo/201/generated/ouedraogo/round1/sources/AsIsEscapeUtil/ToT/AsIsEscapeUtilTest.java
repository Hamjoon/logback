package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    /**
     * Verify that the method appends a back‑slash followed by the supplied
     * character when the buffer is initially empty.
     */
    @Test
    public void escape_AppendsBackslashAndChar_ToEmptyBuffer() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, 'x', 0);

        assertEquals("\\x", buf.toString());
    }

    /**
     * Verify that existing content in the buffer is preserved and the new
     * escaped characters are appended at the end.
     */
    @Test
    public void escape_AppendsBackslashAndChar_ToNonEmptyBuffer() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer("pre");

        util.escape(null, buf, 'y', 5);

        assertEquals("pre\\y", buf.toString());
    }

    /**
     * Run the method with a variety of “next” characters, including whitespace,
     * control characters and characters that are themselves a back‑slash.
     * The expected result is always a leading back‑slash followed by the exact
     * character supplied.
     */
    @Test
    public void escape_HandlesVariousNextCharacters() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        char[] testChars = {'a', '\\', '\n', '\t', ' ', '🚀'};
        String[] expected = {"\\a", "\\\\", "\\\n", "\\\t", "\\ ", "\\🚀"};

        for (int i = 0; i < testChars.length; i++) {
            util.escape("", buf, testChars[i], i);
            assertEquals("Failed for char: " + testChars[i],
                    expected[i], buf.substring(buf.length() - expected[i].length()));
        }

        // Full buffer should contain the concatenation of all expected fragments
        StringBuilder fullExpected = new StringBuilder();
        for (String s : expected) {
            fullExpected.append(s);
        }
        assertEquals(fullExpected.toString(), buf.toString());
    }

    /**
     * The contract states that the first two parameters are ignored.  This test
     * confirms that changing them (including passing {@code null}) does not
     * affect the output.
     */
    @Test
    public void escape_IgnoresEscapeCharsAndPointer() {
        IEscapeUtil util = new AsIsEscapeUtil();

        StringBuffer buf1 = new StringBuffer();
        util.escape("anyString", buf1, 'z', 123);
        assertEquals("\\z", buf1.toString());

        StringBuffer buf2 = new StringBuffer();
        util.escape(null, buf2, 'z', -1);
        assertEquals("\\z", buf2.toString());

        // Re‑invoke with different values to ensure no state is retained
        util.escape("", buf2, 'z', Integer.MAX_VALUE);
        assertEquals("\\z\\z", buf2.toString());
    }

    /**
     * Passing a {@code null} {@link StringBuffer} should result in a
     * {@link NullPointerException}.  The method does not guard against this,
     * so the exception is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullBuffer_ThrowsNPE() {
        IEscapeUtil util = new AsIsEscapeUtil();
        util.escape("", null, 'c', 0);
    }

    /**
     * Demonstrates that the method can be called repeatedly and that each call
     * consistently appends exactly two characters (a back‑slash and the
     * supplied character), regardless of prior state.
     */
    @Test
    public void escape_MultipleSequentialCalls_ConsistentResult() {
        IEscapeUtil util = new AsIsEscapeUtil();
        StringBuffer buf = new StringBuffer();

        for (char c = '0'; c <= '3'; c++) {
            util.escape("", buf, c, c);
        }

        assertThat(buf.length(), is(8));
        assertEquals("\\0\\1\\2\\3", buf.toString());
    }
}

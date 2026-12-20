package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final IEscapeUtil escapeUtil = new RestrictedEscapeUtil();

    /**
     * When the character to be escaped is present in the supplied escapeChars string,
     * the method should simply append that character to the buffer (no leading back‑slash).
     */
    @Test
    public void shouldAppendCharWhenInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'b';
        int pointer = 0; // pointer is not used by the implementation

        escapeUtil.escape(escapeChars, buf, next, pointer);

        assertEquals("b", buf.toString());
    }

    /**
     * When the character to be escaped is NOT present in the supplied escapeChars string,
     * the method must prepend a back‑slash before appending the character.
     */
    @Test
    public void shouldPrependBackslashWhenCharNotInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'z';
        int pointer = 42; // any value – implementation ignores it

        escapeUtil.escape(escapeChars, buf, next, pointer);

        assertEquals("\\z", buf.toString());
    }

    /**
     * An empty escapeChars string means *no* character is considered escaped.
     * The method must therefore always prepend a back‑slash.
     */
    @Test
    public void emptyEscapeCharsAlwaysPrependsBackslash() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'x';

        escapeUtil.escape(escapeChars, buf, next, 0);

        assertEquals("\\x", buf.toString());
    }

    /**
     * The pointer argument does not influence the algorithm.
     * Running the method with different pointer values must produce identical results.
     */
    @Test
    public void pointerHasNoEffectOnResult() {
        String escapeChars = "mno";
        char next = 'p';

        StringBuffer buf1 = new StringBuffer();
        escapeUtil.escape(escapeChars, buf1, next, -1);
        String resultMinusOne = buf1.toString();

        StringBuffer buf2 = new StringBuffer();
        escapeUtil.escape(escapeChars, buf2, next, 12345);
        String resultLarge = buf2.toString();

        assertEquals(resultMinusOne, resultLarge);
        assertEquals("\\p", resultMinusOne);
    }

    /**
     * Supplying a {@code null} escapeChars argument should raise a NullPointerException,
     * because the implementation calls {@code escapeChars.indexOf(...)} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void nullEscapeCharsThrowsNPE() {
        StringBuffer buf = new StringBuffer();
        escapeUtil.escape(null, buf, 'a', 0);
    }

    /**
     * Supplying a {@code null} buffer argument should also raise a NullPointerException,
     * as the implementation attempts to call {@code buf.append(...)}.
     */
    @Test(expected = NullPointerException.class)
    public void nullBufferThrowsNPE() {
        escapeUtil.escape("abc", null, 'a', 0);
    }

    /**
     * Verify that the method correctly handles the back‑slash character itself.
     * If back‑slash is *not* part of the escapeChars, it must be escaped as \"\\\".
     */
    @Test
    public void backslashNotInEscapeCharsIsEscaped() {
        String escapeChars = "ab";
        StringBuffer buf = new StringBuffer();
        char next = '\\';

        escapeUtil.escape(escapeChars, buf, next, 0);

        assertEquals("\\\\", buf.toString()); // first backslash added by method, second is the original char
    }

    /**
     * If back‑slash *is* included in the escapeChars, it should be appended without an extra back‑slash.
     */
    @Test
    public void backslashInEscapeCharsIsAppendedDirectly() {
        String escapeChars = "\\ab";
        StringBuffer buf = new StringBuffer();
        char next = '\\';

        escapeUtil.escape(escapeChars, buf, next, 0);

        assertEquals("\\", buf.toString());
    }
}

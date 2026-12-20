package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * Typical case: the character to be escaped is listed in {@code escapeChars}.
     * The method should simply append the character itself.
     */
    @Test
    public void testEscape_CharInEscapeChars_AppendedDirectly() {
        String escapeChars = "nrt";               // typical escape characters
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'n';
        int pointer = 0;                         // pointer is ignored

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("prefixn", buf.toString());
    }

    /**
     * Typical case: the character is **not** listed in {@code escapeChars}.
     * The method must prepend a back‑slash before the character.
     */
    @Test
    public void testEscape_CharNotInEscapeChars_BackslashPrepended() {
        String escapeChars = "nrt";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 42;    // arbitrary, not used

        util.escape(escapeChars, buf, next, pointer);

        assertEquals("\\x", buf.toString());
    }

    /**
     * Edge case: {@code escapeChars} is an empty string.
     * No character can be recognised, therefore every {@code next}
     * must be escaped with a back‑slash.
     */
    @Test
    public void testEscape_EmptyEscapeChars_EveryCharEscaped() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'a';

        util.escape(escapeChars, buf, next, 0);

        assertEquals("\\a", buf.toString());
    }

    /**
     * Edge case: {@code escapeChars} contains the back‑slash itself.
     * When {@code next} is a back‑slash the method should *not* add an extra one.
     */
    @Test
    public void testEscape_BackslashInEscapeChars_AppendsSingleBackslash() {
        String escapeChars = "\\";
        StringBuffer buf = new StringBuffer();
        char next = '\\';

        util.escape(escapeChars, buf, next, 0);

        assertEquals("\\", buf.toString());
    }

    /**
     * Edge case: {@code escapeChars} does **not** contain a back‑slash.
     * The method must escape a back‑slash by producing two back‑slashes.
     */
    @Test
    public void testEscape_BackslashNotInEscapeChars_EscapesWithTwoBackslashes() {
        String escapeChars = "";   // does not contain '\\'
        StringBuffer buf = new StringBuffer();
        char next = '\\';

        util.escape(escapeChars, buf, next, 0);

        assertEquals("\\\\", buf.toString());
    }

    /**
     * Edge case: Unicode character not present in {@code escapeChars}.
     * The method should still prepend a back‑slash.
     */
    @Test
    public void testEscape_UnicodeChar_NotInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = '\u00A9'; // ©

        util.escape(escapeChars, buf, next, 0);

        assertEquals("\\©", buf.toString());
    }

    /**
     * Verify that the {@code pointer} argument is truly ignored.
     * Changing its value must not affect the output.
     */
    @Test
    public void testEscape_PointerIgnored() {
        String escapeChars = "n";
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, 'x', 0);
        util.escape(escapeChars, buf2, 'x', 9999);

        assertEquals(buf1.toString(), buf2.toString());
        assertEquals("\\x", buf1.toString());
    }

    /**
     * Error scenario: {@code escapeChars} is {@code null}.
     * The implementation uses {@code String#indexOf}, which throws
     * {@link NullPointerException}. The test asserts that this exception
     * is indeed propagated.
     */
    @Test(expected = NullPointerException.class)
    public void testEscape_NullEscapeChars_NullPointerException() {
        String escapeChars = null;
        StringBuffer buf = new StringBuffer();
        char next = 'a';

        util.escape(escapeChars, buf, next, 0);
    }

    /**
     * Error scenario: {@code buf} is {@code null}.
     * Any attempt to {@code append} on a null reference must raise
     * {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testEscape_NullBuffer_NullPointerException() {
        String escapeChars = "a";
        StringBuffer buf = null;
        char next = 'a';

        util.escape(escapeChars, buf, next, 0);
    }

    /**
     * Verify that the method does not modify the original buffer content
     * before the point of invocation.
     */
    @Test
    public void testEscape_BufferPreservesExistingContent() {
        String escapeChars = "n";
        StringBuffer buf = new StringBuffer("already");
        char next = 'n';

        util.escape(escapeChars, buf, next, 0);

        assertEquals("alreadyn", buf.toString());
    }
}

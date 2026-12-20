package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AsIsEscapeUtilTest {

    /**
     * List of public methods in AsIsEscapeUtil:
     *  - void escape(String escapeChars, StringBuffer buf, char next, int pointer)
     */

    private final IEscapeUtil util = new AsIsEscapeUtil();

    @Test
    public void escape_AppendsBackslashAndChar_ToEmptyBuffer() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'a', 0);
        assertEquals("\\a", buf.toString());
    }

    @Test
    public void escape_AppendsBackslashAndChar_ToPrepopulatedBuffer() {
        StringBuffer buf = new StringBuffer("pre");
        util.escape("xyz", buf, 'Z', 10);
        assertEquals("pre\\Z", buf.toString());
    }

    @Test
    public void escape_AppendsTwoBackslashes_WhenNextCharIsBackslash() {
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, '\\', 5);
        // first backslash added by the method, second is the escaped 'next' char
        assertEquals("\\\\", buf.toString());
    }

    @Test
    public void escape_HandlesUnicodeCharacterCorrectly() {
        char snowman = '\u2603';
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, snowman, 3);
        assertEquals("\\" + snowman, buf.toString());
    }

    @Test
    public void escape_IgnoresEscapeCharsArgument() {
        StringBuffer buf = new StringBuffer();
        util.escape("ignoredChars", buf, 'x', 99);
        assertEquals("\\x", buf.toString());
    }

    @Test
    public void escape_IgnoresPointerArgument() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'y', -1);
        assertEquals("\\y", buf.toString());
    }

    @Test
    public void escape_WithNullEscapeCharsDoesNotThrow() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, 'b', 0);
        assertEquals("\\b", buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void escape_WithNullBufferThrowsNPE() {
        util.escape(null, null, 'c', 0);
    }

    @Test
    public void escape_MultipleCallsAccumulateCorrectly() {
        StringBuffer buf = new StringBuffer();
        util.escape(null, buf, '1', 0);
        util.escape(null, buf, '2', 0);
        util.escape(null, buf, '3', 0);
        assertEquals("\\1\\2\\3", buf.toString());
    }

    @Test
    public void escape_DoesNotModifyOriginalStringBufferReference() {
        StringBuffer original = new StringBuffer("orig");
        StringBuffer copy = new StringBuffer(original);
        util.escape(null, copy, 'k', 0);
        // original should stay unchanged
        assertEquals("orig", original.toString());
        // copy should have the escaped char appended
        assertEquals("orig\\k", copy.toString());
    }
}

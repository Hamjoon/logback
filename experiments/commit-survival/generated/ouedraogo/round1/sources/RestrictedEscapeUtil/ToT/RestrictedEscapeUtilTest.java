package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    /**
     * Helper to invoke the escape method.
     */
    private void escape(IEscapeUtil util, String escapeChars, StringBuffer buf, char next, int pointer) {
        util.escape(escapeChars, buf, next, pointer);
    }

    @Test
    public void testEscapeCharPresentInEscapeChars_AppendsOnlyTheChar() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer("prefix");
        // 'a' is present in the escapeChars string
        escape(util, "abc", buf, 'b', 0);
        assertEquals("prefixb", buf.toString());
    }

    @Test
    public void testEscapeCharNotPresent_AppendsBackslashThenChar() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // 'z' is not in the escapeChars string
        escape(util, "abc", buf, 'z', 5);
        assertEquals("\\z", buf.toString());
    }

    @Test
    public void testEscapeBackslashWhenBackslashIsInEscapeChars_AppendsSingleBackslash() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // backslash is part of escapeChars, so it should be appended as‑is
        escape(util, "\\", buf, '\\', 1);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscapeBackslashWhenBackslashNotInEscapeChars_AppendsDoubleBackslash() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // backslash not listed in escapeChars, so method should prepend a backslash
        escape(util, "abc", buf, '\\', 2);
        assertEquals("\\\\", buf.toString());
    }

    @Test
    public void testEmptyEscapeChars_AlwaysPrependsBackslash() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();
        escape(util, "", buf, 'x', 0);
        assertEquals("\\x", buf.toString());

        buf.setLength(0);
        escape(util, "", buf, '\\', 0);
        // backslash also not in the empty set -> two backslashes
        assertEquals("\\\\", buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testNullEscapeChars_ThrowsNPE() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();
        // Passing null for escapeChars should cause a NPE inside indexOf()
        escape(util, null, buf, 'a', 0);
    }

    @Test(expected = NullPointerException.class)
    public void testNullBuffer_ThrowsNPE() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        // Passing null buffer will cause a NPE when trying to append
        escape(util, "abc", null, 'a', 0);
    }

    @Test
    public void testMultipleSequentialEscapes_MaintainsCorrectBufferState() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // sequence: a (escaped), x (not escaped), backslash (escaped), y (not escaped)
        escape(util, "a\\", buf, 'a', 0);   // in escape set -> "a"
        escape(util, "a\\", buf, 'x', 1);   // not in set -> "\x"
        escape(util, "a\\", buf, '\\', 2);  // in set -> "\"
        escape(util, "a\\", buf, 'y', 3);   // not in set -> "\y"

        // Expected buffer: "a\\x\\y"
        // Explanation:
        // after first call: "a"
        // after second: "a\\x"
        // after third: "a\\x\\"   (single backslash)
        // after fourth: "a\\x\\y"
        assertEquals("a\\x\\y", buf.toString());
    }

    @Test
    public void testPointerParameterIsIgnored_ButCanBeAnyValue() {
        IEscapeUtil util = new RestrictedEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // Use a variety of pointer values; result should be identical to when pointer is 0
        escape(util, "ab", buf, 'c', -10);
        String resultMinus10 = buf.toString();

        buf.setLength(0);
        escape(util, "ab", buf, 'c', 0);
        String resultZero = buf.toString();

        buf.setLength(0);
        escape(util, "ab", buf, 'c', 12345);
        String resultLarge = buf.toString();

        assertEquals("\\c", resultMinus10);
        assertEquals("\\c", resultZero);
        assertEquals("\\c", resultLarge);
    }
}

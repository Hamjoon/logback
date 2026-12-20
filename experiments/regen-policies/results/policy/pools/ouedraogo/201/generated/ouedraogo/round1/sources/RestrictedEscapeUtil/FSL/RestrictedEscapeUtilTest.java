package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    private final RestrictedEscapeUtil util = new RestrictedEscapeUtil();

    /**
     * When the character to escape is present in the additional escape characters,
     * the method should append the character itself without a preceding backslash.
     */
    @Test
    public void escape_AppendsCharWhenInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer("pre");
        char next = 'b';
        util.escape(escapeChars, buf, next, 0);
        assertEquals("preb", buf.toString());

        // also test when buffer is initially empty
        buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 42);
        assertEquals("b", buf.toString());
    }

    /**
     * When the character to escape is NOT present in the additional escape characters,
     * the method should prepend a backslash before the character.
     */
    @Test
    public void escape_PrependsBackslashWhenCharNotInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        util.escape(escapeChars, buf, next, 5);
        assertEquals("\\x", buf.toString());

        // buffer already contains data
        buf.append("foo");
        util.escape(escapeChars, buf, next, 10);
        assertEquals("foo\\x", buf.toString());
    }

    /**
     * An empty escapeChars string means no character is considered escaped,
     * therefore every character should be prefixed with a backslash.
     */
    @Test
    public void escape_EmptyEscapeCharsAlwaysPrependsBackslash() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, 'y', 0);
        assertEquals("\\y", buf.toString());

        // another character
        util.escape(escapeChars, buf, 'Z', 1);
        assertEquals("\\y\\Z", buf.toString());
    }

    /**
     * If escapeChars is null, the implementation will throw a NullPointerException
     * because it dereferences the argument without a guard.
     */
    @Test(expected = NullPointerException.class)
    public void escape_NullEscapeCharsThrowsNPE() {
        util.escape(null, new StringBuffer(), 'a', 0);
    }

    /**
     * The backslash character itself is treated like any other character.
     * If it is not listed in escapeChars, it should be escaped as "\\".
     */
    @Test
    public void escape_BackslashNotInEscapeCharsIsEscaped() {
        String escapeChars = "n"; // does NOT contain backslash
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, '\\', 0);
        assertEquals("\\\\", buf.toString());
    }

    /**
     * When the backslash character is part of escapeChars, it should be appended
     * directly without an extra backslash.
     */
    @Test
    public void escape_BackslashInEscapeCharsIsNotEscaped() {
        String escapeChars = "\\"; // contains backslash
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, '\\', 0);
        assertEquals("\\", buf.toString());
    }

    /**
     * Verify that Unicode characters are handled correctly.
     */
    @Test
    public void escape_UnicodeCharacterInEscapeChars() {
        String euro = "\u20AC"; // Euro sign
        String escapeChars = euro;
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, '\u20AC', 0);
        assertEquals(euro, buf.toString());
    }

    /**
     * The pointer argument is not used by the current implementation.
     * This test confirms that varying the pointer does not affect the output.
     */
    @Test
    public void escape_PointerParameterIsIgnored() {
        String escapeChars = "xyz";
        char next = 'y';
        StringBuffer buf1 = new StringBuffer();
        StringBuffer buf2 = new StringBuffer();

        util.escape(escapeChars, buf1, next, 0);
        util.escape(escapeChars, buf2, next, 999);
        assertEquals(buf1.toString(), buf2.toString());
    }

    /**
     * Ensure that the method does not modify the escapeChars string.
     */
    @Test
    public void escape_DoesNotModifyEscapeChars() {
        String original = "abc";
        String escapeChars = new String(original); // make a distinct instance
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, 'a', 0);
        // escapeChars should remain unchanged
        assertEquals(original, escapeChars);
    }

    /**
     * Test that multiple consecutive calls correctly accumulate results.
     */
    @Test
    public void escape_MultipleCallsAccumulateCorrectly() {
        String escapeChars = "12";
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, '1', 0); // should be '1'
        util.escape(escapeChars, buf, '3', 1); // should be "\3"
        util.escape(escapeChars, buf, '2', 2); // should be '2'
        util.escape(escapeChars, buf, '\\', 3); // should be "\\\\"
        assertEquals("1\\32\\\\", buf.toString());
    }
}

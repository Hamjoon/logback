package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RestrictedEscapeUtilTest {

    // ----------------------------------------------------------------------
    //  Public methods extracted from RestrictedEscapeUtil
    // ----------------------------------------------------------------------
    // 1. void escape(String escapeChars, StringBuffer buf, char next, int pointer)

    /**
     * Helper to create a fresh RestrictedEscapeUtil instance.
     */
    private RestrictedEscapeUtil createUtil() {
        return new RestrictedEscapeUtil();
    }

    // ----------------------------------------------------------------------
    //  Basic functional tests
    // ----------------------------------------------------------------------
    @Test
    public void testEscape_WithCharInEscapeChars_AppendsCharOnly() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("abc", buf, 'b', 0);
        assertEquals("b", buf.toString());
    }

    @Test
    public void testEscape_WithCharNotInEscapeChars_AppendsBackslashAndChar() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("abc", buf, 'x', 0);
        assertEquals("\\x", buf.toString());
    }

    @Test
    public void testEscape_EmptyEscapeChars_AlwaysPrependsBackslash() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("", buf, 'z', 0);
        assertEquals("\\z", buf.toString());

        // calling again with a different char should continue to prepend backslash
        util.escape("", buf, 'y', 5);
        assertEquals("\\z\\y", buf.toString());
    }

    @Test
    public void testEscape_MultipleCalls_AccumulatesCorrectly() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("12", buf, '1', 0); // in escape list
        util.escape("12", buf, '3', 1); // not in escape list
        util.escape("12", buf, '2', 2); // in escape list
        util.escape("12", buf, '4', 3); // not in escape list

        // Expected: "1\\3 2\\4" without spaces
        assertEquals("1\\32\\4", buf.toString());
    }

    @Test
    public void testEscape_PointerParameter_IsIgnored() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Use a variety of pointer values; result should be identical to using 0
        util.escape("x", buf, 'x', -10);
        util.escape("x", buf, 'y', 0);
        util.escape("x", buf, 'z', 9999);

        // 'x' is escaped, others are not
        assertEquals("x\\y\\z", buf.toString());
    }

    // ----------------------------------------------------------------------
    //  Edge case and exception handling tests
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testEscape_NullEscapeChars_ThrowsNPE() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        // escapeChars is null -> should throw NPE when indexOf is called
        util.escape(null, buf, 'a', 0);
    }

    @Test(expected = NullPointerException.class)
    public void testEscape_NullStringBuffer_ThrowsNPE() {
        RestrictedEscapeUtil util = createUtil();
        // buf is null -> should throw NPE when append is called
        util.escape("abc", null, 'a', 0);
    }

    @Test
    public void testEscape_EscapeCharIsBackslash_BackslashIsTreatedLikeAnyOtherChar() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Backslash is not in the escape list, so it should be escaped with another backslash
        util.escape("abc", buf, '\\', 0);
        assertEquals("\\\\", buf.toString());

        // If we add backslash to the escape list, it should be appended directly
        buf.setLength(0);
        util.escape("\\abc", buf, '\\', 0);
        assertEquals("\\", buf.toString());
    }

    @Test
    public void testEscape_UnicodeCharacters() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Unicode character that is in the escape list
        util.escape("\u2603\u20AC", buf, '\u2603', 0); // Snowman
        assertEquals("\u2603", buf.toString());

        // Unicode character not in the escape list
        buf.setLength(0);
        util.escape("\u2603\u20AC", buf, '\u00A9', 0); // ©
        assertEquals("\\\u00A9", buf.toString());
    }

    @Test
    public void testEscape_CharacterZero() {
        RestrictedEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();

        // Char with code 0, not in escape list
        util.escape("abc", buf, '\0', 0);
        assertEquals("\\\0", buf.toString());
    }
}

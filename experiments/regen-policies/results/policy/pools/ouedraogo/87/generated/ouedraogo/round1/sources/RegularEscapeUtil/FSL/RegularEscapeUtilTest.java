package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link RegularEscapeUtil}.
 */
public class RegularEscapeUtilTest {

    /**
     * Verify that characters listed in the additional escape list are simply appended.
     */
    @Test
    public void testEscape_AppendsWhenInAdditionalEscapeChars() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String additional = "xyz";                 // 'x', 'y', 'z' are treated as normal chars
        StringBuffer buf = new StringBuffer();

        util.escape(additional, buf, 'x', 1);
        util.escape(additional, buf, 'y', 2);
        util.escape(additional, buf, 'z', 3);

        assertEquals("xyz", buf.toString());
    }

    /**
     * The underscore '_' is a special escape that is swallowed unless it is explicitly
     * listed in the additional escape characters.
     */
    @Test
    public void testEscape_UnderscoreSwallowedByDefault() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();

        // No additional escape chars – '_' should be ignored.
        util.escape("", buf, '_', 5);
        assertEquals("", buf.toString());

        // If '_' is part of the additional list it must be emitted.
        buf.setLength(0);
        util.escape("_", buf, '_', 5);
        assertEquals("_", buf.toString());
    }

    /**
     * Verify handling of the backslash character.
     */
    @Test
    public void testEscape_BackslashIsAppended() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, '\\', 10);
        assertEquals("\\", buf.toString());
    }

    /**
     * Verify that the standard escape characters (t, r, n) are translated correctly.
     */
    @Test
    public void testEscape_StandardEscapes() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        StringBuffer buf = new StringBuffer();

        util.escape("", buf, 't', 1);
        util.escape("", buf, 'r', 2);
        util.escape("", buf, 'n', 3);

        assertEquals("\t\r\n", buf.toString());
    }

    /**
     * Ensure that an illegal character triggers an IllegalArgumentException with a
     * correctly formatted message that includes the column number and the list of
     * additional escape characters.
     */
    @Test
    public void testEscape_IllegalCharacterThrowsException() {
        RegularEscapeUtil util = new RegularEscapeUtil();
        String additional = "ab";
        StringBuffer buf = new StringBuffer();

        try {
            util.escape(additional, buf, 'c', 42);
            fail("Expected IllegalArgumentException for illegal escape character");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // Verify that the message contains the illegal character, column, and the extra list.
            assertThat(msg, Matchers.containsString("Illegal char 'c at column 42"));
            assertThat(msg, Matchers.containsString(", \\a, \\b"));
            // The standard part of the message should still be present.
            assertThat(msg, Matchers.containsString("Only \\\\, \\_"));
        }
    }

    /**
     * Test the helper that formats the additional escape characters for error messages.
     */
    @Test
    public void testFormatEscapeCharsForListing() {
        RegularEscapeUtil util = new RegularEscapeUtil();

        // Empty string should yield an empty suffix.
        assertEquals("", util.formatEscapeCharsForListing(""));

        // Typical case.
        assertEquals(", \\a, \\b, \\c", util.formatEscapeCharsForListing("abc"));

        // Characters that need escaping themselves (e.g., backslash) are handled uniformly.
        assertEquals(", \\\\, \\_", util.formatEscapeCharsForListing("\\_"));
    }

    /**
     * Verify that {@code basicEscape} correctly translates all supported escape sequences.
     */
    @Test
    public void testBasicEscape_AllSupportedSequences() {
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        String expected = "\n\r\t\f\b\"'\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Verify that {@code basicEscape} leaves unknown escape sequences untouched (the backslash
     * is consumed and the following character is emitted as‑is).
     */
    @Test
    public void testBasicEscape_UnknownEscapeIsPassedThrough() {
        String input = "a\\xb\\yc";
        // Expected: backslash removed, 'x' and 'y' stay, rest unchanged.
        String expected = "axb yc";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Verify that strings without any backslashes are returned unchanged.
     */
    @Test
    public void testBasicEscape_NoEscapes() {
        String input = "plain text";
        assertEquals(input, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Edge case: a trailing backslash with no following character should be emitted as a
     * literal backslash.
     */
    @Test
    public void testBasicEscape_TrailingBackslash() {
        String input = "ends\\";
        assertEquals("ends\\", RegularEscapeUtil.basicEscape(input));
    }
}

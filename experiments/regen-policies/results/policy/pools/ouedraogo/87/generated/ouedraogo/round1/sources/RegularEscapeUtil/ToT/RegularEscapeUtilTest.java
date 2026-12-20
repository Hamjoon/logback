package ch.qos.logback.core.pattern.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RegularEscapeUtilTest {

    private final RegularEscapeUtil util = new RegularEscapeUtil();

    /**
     * Test the {@code escape} method for characters that are part of the
     * additional escape set supplied by the caller.
     */
    @Test
    public void escape_additionalEscapeChars_appended() {
        String additional = "$%";          // characters that should be treated as literals
        StringBuffer buf = new StringBuffer();

        util.escape(additional, buf, '$', 1);
        util.escape(additional, buf, '%', 2);
        util.escape(additional, buf, 'x', 3); // not in set – should go to default handling

        // the two first chars must be appended unchanged
        assertEquals("$%x", buf.toString());
    }

    /**
     * Verify that the special escape sequences defined by the switch statement
     * behave as documented.
     */
    @Test
    public void escape_specialSequences_areTranslated() {
        StringBuffer buf = new StringBuffer();

        // ordinary backslash – should be emitted
        util.escape("", buf, '\\', 0);
        // tab, carriage‑return, newline
        util.escape("", buf, 't', 1);
        util.escape("", buf, 'r', 2);
        util.escape("", buf, 'n', 3);
        // underscore – swallowed (no output)
        util.escape("", buf, '_', 4);

        assertEquals("\\\t\r\n", buf.toString());
    }

    /**
     * Ensure that a character not recognised by {@code escape} triggers the
     * expected {@link IllegalArgumentException} with a correctly formatted
     * message that includes the additional escape characters.
     */
    @Test
    public void escape_illegalCharacter_throwsExceptionWithMessage() {
        String additional = "$%";
        StringBuffer buf = new StringBuffer();
        char illegal = 'Z';
        int pointer = 42;

        try {
            util.escape(additional, buf, illegal, pointer);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Expected – check that the message contains the illegal char,
            // the pointer, and the list of additional escape chars.
            String msg = e.getMessage();
            assertThat(msg, containsString("Illegal char 'Z"));
            assertThat(msg, containsString("at column 42"));
            assertThat(msg, containsString("\\$"));
            assertThat(msg, containsString("\\%"));
            // ensure the standard escapes are mentioned
            assertThat(msg, containsString("\\t"));
            assertThat(msg, containsString("\\n"));
            assertThat(msg, containsString("\\r"));
            assertThat(msg, containsString("\\\\"));
            assertThat(msg, containsString("\\_"));
        }
    }

    /**
     * Test {@code formatEscapeCharsForListing} with an empty string – it should
     * return an empty string (no leading comma).
     */
    @Test
    public void formatEscapeCharsForListing_emptyString() {
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result);
    }

    /**
     * Verify the comma‑separated formatting for a typical set of characters.
     */
    @Test
    public void formatEscapeCharsForListing_multipleChars() {
        String result = util.formatEscapeCharsForListing("$%#");
        // Expected: ", \\", ", \\$", ", \\%", ", \\#"
        assertEquals(", \\$" + ", \\%" + ", \\#", result);
    }

    /**
     * Exercise {@code basicEscape} with a mixture of recognized escape sequences,
     * ordinary characters and a trailing backslash.
     */
    @Test
    public void basicEscape_mixedEscapesAndTrailingBackslash() {
        String input = "line1\\nline2\\tend\\\\";
        String expected = "line1\nline2\tend\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Verify that unknown escape sequences are left unchanged (the backslash
     * is retained and the following character is treated as a normal character).
     */
    @Test
    public void basicEscape_unknownEscapeSequence_isPreserved() {
        String input = "a\\qb\\z";
        // 'q' and 'z' are not recognized – the backslashes stay.
        String expected = "a\\qb\\z";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Edge case: an input consisting of a single backslash should be returned
     * unchanged because there is no following character to form an escape.
     */
    @Test
    public void basicEscape_singleBackslash() {
        assertEquals("\\", RegularEscapeUtil.basicEscape("\\"));
    }

    /**
     * Edge case: empty string should round‑trip unchanged.
     */
    @Test
    public void basicEscape_emptyString() {
        assertEquals("", RegularEscapeUtil.basicEscape(""));
    }

    /**
     * Verify handling of all supported single‑character escapes.
     */
    @Test
    public void basicEscape_allSupportedEscapes() {
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        String expected = "\n\r\t\f\b\"'\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }
}

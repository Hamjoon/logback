package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DatePatternToRegexUtilTest {

    /**
     * Verify that the constructor correctly stores the supplied pattern
     * and computes its length.
     */
    @Test
    public void testConstructorInitialisesFields() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);

        // The fields are package‑private, therefore the test class can
        // access them directly.
        assertEquals("Pattern should be stored unchanged", pattern, util.datePattern);
        assertEquals("Length should match pattern length", pattern.length(), util.datePatternLength);
    }

    /**
     * Passing {@code null} to the constructor should result in a
     * {@link NullPointerException} because the implementation immediately
     * calls {@code datePattern.length()}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPatternThrowsNPE() {
        new DatePatternToRegexUtil(null);
    }

    /**
     * An empty pattern results in an empty regex. The tokenisation loop
     * will produce an empty list, therefore the StringBuilder stays empty.
     */
    @Test
    public void testToRegexWithEmptyPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertNotNull("Result should never be null", regex);
        assertEquals("Empty pattern must produce empty regex", "", regex);
    }

    /**
     * Basic sanity check for a typical date‑time pattern. We do not assert
     * the exact regex (the mapping logic lives in {@code CharSequenceToRegexMapper}),
     * but we verify that the method returns a non‑null, non‑empty string and
     * that it does not throw any exception.
     */
    @Test
    public void testToRegexWithCommonPattern() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String regex = util.toRegex();

        assertNotNull("Regex must not be null", regex);
        assertThat("Regex should contain at least one escaped digit class", regex, containsString("\\d"));
        // The exact shape is implementation dependent; ensure it is not the raw pattern.
        assertNotEquals("Regex should differ from the original pattern", pattern, regex);
    }

    /**
     * Pattern containing only literal characters (no date‑format symbols).
     * The mapper should treat each literal as a literal regex token.
     */
    @Test
    public void testToRegexWithLiteralOnlyPattern() {
        String pattern = "log-file.txt";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String regex = util.toRegex();

        assertNotNull(regex);
        // Literals are usually escaped; we expect the dot to be escaped.
        assertThat(regex, containsString("\\."));
    }

    /**
     * Pattern with repeated identical characters (e.g., "yyyyyy").
     * The tokeniser groups consecutive identical characters, so the mapper
     * receives a single {@code CharSequenceState} with an occurrence count.
     * We only verify that the method completes without error.
     */
    @Test
    public void testToRegexWithRepeatedCharacters() {
        String pattern = "yyyyyy";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String regex = util.toRegex();

        assertNotNull(regex);
        // The result should contain a digit class (year is numeric).
        assertThat(regex, containsString("\\d"));
    }

    /**
     * Pattern that mixes literals and format symbols, e.g. "yyyy/MM/dd 'at' HH:mm".
     * The quoted literal should be treated as a literal token.
     */
    @Test
    public void testToRegexWithMixedLiteralsAndQuotes() {
        String pattern = "yyyy/MM/dd 'at' HH:mm";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String regex = util.toRegex();

        assertNotNull(regex);
        // Verify that the word "at" appears literally in the generated regex.
        assertThat(regex, containsString("at"));
    }

    /**
     * Extremely long pattern to ensure the utility can handle large inputs
     * without performance degradation or stack overflow.
     */
    @Test
    public void testToRegexWithVeryLongPattern() {
        StringBuilder sb = new StringBuilder();
        // Build a pattern consisting of 1000 repetitions of "yyyy-MM-dd HH:mm:ss.SSS "
        for (int i = 0; i < 100; i++) {
            sb.append("yyyy-MM-dd HH:mm:ss.SSS ");
        }
        String longPattern = sb.toString().trim();
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(longPattern);
        String regex = util.toRegex();

        assertNotNull(regex);
        // The regex should be longer than the original pattern because each
        // date field is turned into a regex fragment (e.g., "\\d{4}").
        assertTrue("Generated regex should be longer than the source pattern",
                regex.length() > longPattern.length());
    }
}

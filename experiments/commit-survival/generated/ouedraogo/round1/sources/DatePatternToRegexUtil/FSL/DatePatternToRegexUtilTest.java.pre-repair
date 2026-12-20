package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

/**
 * Comprehensive unit tests for {@link DatePatternToRegexUtil}.
 *
 * The tests focus on the internal tokenisation logic (the private {@code tokenize()}
 * method) because the public {@code toRegex()} method delegates to
 * {@link CharSequenceToRegexMapper} whose behaviour is not part of the supplied
 * API.  For an empty pattern the mapper is never invoked, therefore we can also
 * safely assert the result of {@code toRegex()} for that edge case.
 *
 * Reflection is used to access the private {@code tokenize()} method and to
 * inspect the internal state of {@link CharSequenceState} objects (the
 * character they represent and the number of consecutive occurrences).  This
 * approach respects the restriction of using only the classes, constructors
 * and methods that appear in the supplied source code.
 */
public class DatePatternToRegexUtilTest {

    /**
     * Helper that invokes the private {@code tokenize()} method on the supplied
     * {@code DatePatternToRegexUtil} instance.
     *
     * @param util the instance under test
     * @return the list of {@link CharSequenceState} objects produced by tokenisation
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /**
     * Retrieves the character stored inside a {@link CharSequenceState} instance.
     *
     * @param state the state object
     * @return the character it represents
     * @throws Exception if reflection fails
     */
    private char getStateChar(CharSequenceState state) throws Exception {
        // The source code of CharSequenceState is not provided; we try the most
        // likely field names using reflection.
        Field f;
        try {
            f = CharSequenceState.class.getDeclaredField("c");
        } catch (NoSuchFieldException e) {
            // fallback – some implementations use 'character' or similar
            f = CharSequenceState.class.getDeclaredField("character");
        }
        f.setAccessible(true);
        return f.getChar(state);
    }

    /**
     * Retrieves the occurrence count stored inside a {@link CharSequenceState}
     * instance.
     *
     * @param state the state object
     * @return the number of consecutive occurrences
     * @throws Exception if reflection fails
     */
    private int getStateOccurrences(CharSequenceState state) throws Exception {
        // Again we try common field names.
        Field f;
        try {
            f = CharSequenceState.class.getDeclaredField("occurrences");
        } catch (NoSuchFieldException e) {
            // alternative name used in some versions
            f = CharSequenceState.class.getDeclaredField("count");
        }
        f.setAccessible(true);
        return f.getInt(state);
    }

    /** --------------------------------------------------------------------- *
     *  Test that an empty pattern yields an empty regex and that tokenisation
     *  returns an empty list.
     *  --------------------------------------------------------------------- */
    @Test
    public void testEmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        // toRegex should return an empty string because no CharSequenceState objects exist.
        assertEquals("Empty pattern should produce empty regex", "", util.toRegex());

        // Tokenisation of an empty pattern must yield an empty list.
        List<CharSequenceState> tokens = invokeTokenize(util);
        assertNotNull("Token list must not be null", tokens);
        assertTrue("Token list should be empty for empty pattern", tokens.isEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  Verify that tokenisation groups consecutive identical characters
     *  correctly.  The pattern "yyyy-MM-dd" is a typical date format.
     *  --------------------------------------------------------------------- */
    @Test
    public void testTokenizeTypicalDatePattern() throws Exception {
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> tokens = invokeTokenize(util);

        // Expected groups: "yyyy", "-", "MM", "-", "dd"
        assertEquals("Pattern should be split into 5 token groups", 5, tokens.size());

        // Verify each group
        char[] expectedChars = {'y', '-', 'M', '-', 'd'};
        int[]   expectedCounts = {4, 1, 2, 1, 2};

        for (int i = 0; i < tokens.size(); i++) {
            CharSequenceState state = tokens.get(i);
            assertEquals("Group " + i + " character", expectedChars[i], getStateChar(state));
            assertEquals("Group " + i + " occurrence count", expectedCounts[i], getStateOccurrences(state));
        }
    }

    /** --------------------------------------------------------------------- *
     *  Patterns containing a mixture of repeated and non‑repeated characters.
     *  The pattern "aabcccdd" should be tokenised into: "aa", "b", "ccc", "dd".
     *  --------------------------------------------------------------------- */
    @Test
    public void testTokenizeMixedRepeats() throws Exception {
        String pattern = "aabcccdd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> tokens = invokeTokenize(util);

        assertEquals("Should produce 4 token groups", 4, tokens.size());

        char[] expectedChars = {'a', 'b', 'c', 'd'};
        int[]   expectedCounts = {2, 1, 3, 2};

        for (int i = 0; i < tokens.size(); i++) {
            CharSequenceState state = tokens.get(i);
            assertEquals("Group " + i + " character", expectedChars[i], getStateChar(state));
            assertEquals("Group " + i + " occurrence count", expectedCounts[i], getStateOccurrences(state));
        }
    }

    /** --------------------------------------------------------------------- *
     *  Ensure that a pattern consisting of a single character is tokenised
     *  into a single group with an occurrence count of 1.
     *  --------------------------------------------------------------------- */
    @Test
    public void testTokenizeSingleCharacter() throws Exception {
        String pattern = "X";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> tokens = invokeTokenize(util);

        assertEquals("Single character pattern should yield one token", 1, tokens.size());
        CharSequenceState state = tokens.get(0);
        assertEquals('X', getStateChar(state));
        assertEquals(1, getStateOccurrences(state));
    }

    /** --------------------------------------------------------------------- *
     *  Verify that tokenisation correctly handles patterns that include
     *  special regex meta‑characters (e.g., ".", "*", "?") – they are treated
     *  just like any other literal character.
     *  --------------------------------------------------------------------- */
    @Test
    public void testTokenizeWithRegexMetaCharacters() throws Exception {
        String pattern = ".*?**..";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> tokens = invokeTokenize(util);

        // Expected groups: ".", "*", "?", "*", "*", ".", "."
        // Note that consecutive identical characters are merged.
        char[] expectedChars = {'.', '*', '?', '*', '.'};
        int[]   expectedCounts = {1, 1, 1, 2, 2};

        assertEquals("Pattern with meta‑characters should produce 5 groups", expectedChars.length, tokens.size());

        for (int i = 0; i < tokens.size(); i++) {
            CharSequenceState state = tokens.get(i);
            assertEquals("Group " + i + " character", expectedChars[i], getStateChar(state));
            assertEquals("Group " + i + " count", expectedCounts[i], getStateOccurrences(state));
        }
    }

    /** --------------------------------------------------------------------- *
     *  The public {@code toRegex()} method should return an empty string when the
     *  pattern is empty because the mapper is never consulted.
     *  --------------------------------------------------------------------- */
    @Test
    public void testToRegexEmptyPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        assertEquals("Empty pattern should yield empty regex", "", util.toRegex());
    }
}

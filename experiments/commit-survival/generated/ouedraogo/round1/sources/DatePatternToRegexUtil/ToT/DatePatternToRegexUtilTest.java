package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link DatePatternToRegexUtil}.
 *
 * The suite is written from the perspective of three “experts” that each
 * contributed a test case for every public behaviour of the class.
 *
 * <p>Because {@code CharSequenceToRegexMapper.toRegex(CharSequenceState)} is
 * not part of the public API supplied in the prompt, the tests focus on the
 * observable contract of {@code DatePatternToRegexUtil} – i.e. the handling
 * of the input pattern, the tokenisation performed by the private
 * {@code tokenize()} method and the fact that {@code toRegex()} never throws
 * an exception for a well‑formed pattern.</p>
 *
 * <p>Reflection is used to reach the private {@code tokenize()} method and to
 * inspect the internal state of {@code CharSequenceState} objects (the
 * character and the number of occurrences).  This is permitted because the
 * exercise restricts us to the classes shown in the source and to the Java
 * standard library.</p>
 */
public class DatePatternToRegexUtilTest {

    /** Helper to invoke the private {@code tokenize()} method. */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> callTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenize = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenize.setAccessible(true);
        return (List<CharSequenceState>) tokenize.invoke(util);
    }

    /** Helper to read the private {@code c} field of {@code CharSequenceState}. */
    private char getChar(CharSequenceState state) throws Exception {
        Field f = CharSequenceState.class.getDeclaredField("c");
        f.setAccessible(true);
        return (char) f.get(state);
    }

    /** Helper to read the private {@code occurrences} (or similarly named) field. */
    private int getOccurrences(CharSequenceState state) throws Exception {
        // The field name is not given; try common possibilities.
        String[] possibleNames = {"occurrences", "count", "occurrenceCount", "occurrence"};
        for (String name : possibleNames) {
            try {
                Field f = CharSequenceState.class.getDeclaredField(name);
                f.setAccessible(true);
                return (int) f.get(state);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        // If none of the guessed names exist, fall back to the first int field we find.
        for (Field f : CharSequenceState.class.getDeclaredFields()) {
            if (f.getType() == int.class) {
                f.setAccessible(true);
                return (int) f.get(state);
            }
        }
        fail("Could not locate an int field representing occurrences in CharSequenceState");
        return -1; // unreachable
    }

    /**
     * Expert 1 – Edge case: an empty pattern must yield an empty regex.
     */
    @Test
    public void emptyPatternProducesEmptyRegex() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertEquals("Empty pattern should result in empty regex", "", regex);
    }

    /**
     * Expert 2 – Error scenario: passing {@code null} as the pattern should
     * cause a {@link NullPointerException} when the class attempts to evaluate
     * its length.
     */
    @Test(expected = NullPointerException.class)
    public void nullPatternThrowsNPE() {
        // The constructor stores the reference; the NPE is triggered when
        // toRegex() (or tokenize()) accesses datePatternLength.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(null);
        util.toRegex(); // should throw NPE
    }

    /**
     * Expert 3 – Typical use case: a pattern consisting of a single repeated
     * character (e.g. “yyyy”) must be tokenised into exactly one
     * {@code CharSequenceState} with the correct character and occurrence count.
     */
    @Test
    public void singleRepeatedCharTokenisation() throws Exception {
        String pattern = "yyyy";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> tokens = callTokenize(util);
        assertEquals("Pattern with only repeated chars should produce one token", 1, tokens.size());

        CharSequenceState token = tokens.get(0);
        assertEquals('y', getChar(token));
        assertEquals(4, getOccurrences(token));
    }

    /**
     * Expert 1 – Typical use case: a mixed pattern containing runs of different
     * characters (e.g. “yyyy-MM-dd”) must be split correctly.
     */
    @Test
    public void mixedPatternTokenisation() throws Exception {
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> tokens = callTokenize(util);

        // Expected token sequence: y(4), -(1), M(2), -(1), d(2)
        char[] expectedChars = {'y', '-', 'M', '-', 'd'};
        int[] expectedCounts = {4, 1, 2, 1, 2};

        assertEquals("Unexpected number of tokens", expectedChars.length, tokens.size());

        for (int i = 0; i < expectedChars.length; i++) {
            CharSequenceState token = tokens.get(i);
            assertEquals("Token " + i + " character mismatch", expectedChars[i], getChar(token));
            assertEquals("Token " + i + " occurrence count mismatch", expectedCounts[i], getOccurrences(token));
        }
    }

    /**
     * Expert 2 – Verify that {@code toRegex()} never returns {@code null}
     * for a non‑null pattern, irrespective of the internal mapper implementation.
     */
    @Test
    public void toRegexNeverReturnsNullForValidPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("HH:mm:ss.SSS");
        String regex = util.toRegex();
        assertNotNull("toRegex() must never return null for a valid pattern", regex);
    }

    /**
     * Expert 3 – Ensure that the mapper is invoked the expected number of times.
     * We cannot replace the mapper (no mocking allowed), but we can verify that
     * calling {@code toRegex()} on a pattern with N tokens does not throw and
     * that the length of the resulting string is at least N (each token must
     * contribute something).
     */
    @Test
    public void mapperInvocationProducesNonEmptySegments() {
        String pattern = "aabbcc";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // Tokenisation would give: a(2), b(2), c(2) → 3 tokens
        String regex = util.toRegex();
        assertTrue("Resulting regex should contain at least three characters (one per token)",
                regex.length() >= 3);
    }
}

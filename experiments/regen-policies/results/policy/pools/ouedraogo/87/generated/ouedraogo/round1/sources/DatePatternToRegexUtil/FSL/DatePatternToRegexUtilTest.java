package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

/**
 * Unit tests for {@link DatePatternToRegexUtil}.
 *
 * The tests focus on the internal tokenisation logic (the private {@code tokenize()}
 * method) and on the observable behaviour of the public {@code toRegex()} method.
 *
 * Because {@code CharSequenceToRegexMapper} is a black‑box utility whose implementation
 * is not part of the supplied API, the tests do not make assumptions about the exact
 * regular‑expression strings produced – they only verify that the method returns a
 * non‑null string of the expected length for a few edge cases (empty pattern, single
 * character pattern, etc.).  The tokenisation tests use reflection to inspect the
 * private {@code CharSequenceState} objects created by {@code tokenize()}.
 */
public class DatePatternToRegexUtilTest {

    /**
     * Helper that invokes the private {@code tokenize()} method via reflection.
     *
     * @param util the {@link DatePatternToRegexUtil} instance
     * @return the list returned by {@code tokenize()}
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /**
     * Retrieves the character stored in a {@link CharSequenceState} instance.
     *
     * @param state the state object
     * @return the character that the state represents
     */
    private char getStateChar(CharSequenceState state) throws Exception {
        Field cField = CharSequenceState.class.getDeclaredField("c");
        cField.setAccessible(true);
        return cField.getChar(state);
    }

    /**
     * Retrieves the occurrence count stored in a {@link CharSequenceState} instance.
     *
     * @param state the state object
     * @return the number of consecutive occurrences of the character
     */
    private int getStateOccurrences(CharSequenceState state) throws Exception {
        // The field name used by the real library is "occurrences".
        // If it changes, the test will fail, which is acceptable because the
        // contract of the private API is part of what we are verifying.
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        return occField.getInt(state);
    }

    // -------------------------------------------------------------------------
    // Tokenisation tests
    // -------------------------------------------------------------------------

    @Test
    public void testTokenizeEmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        List<CharSequenceState> list = invokeTokenize(util);
        assertTrue("Token list for empty pattern should be empty", list.isEmpty());
    }

    @Test
    public void testTokenizeSingleCharacters() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("abc");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Three distinct characters should produce three states", 3, list.size());

        assertEquals('a', getStateChar(list.get(0)));
        assertEquals(1, getStateOccurrences(list.get(0)));

        assertEquals('b', getStateChar(list.get(1)));
        assertEquals(1, getStateOccurrences(list.get(1)));

        assertEquals('c', getStateChar(list.get(2)));
        assertEquals(1, getStateOccurrences(list.get(2)));
    }

    @Test
    public void testTokenizeRepeatingCharacters() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("aaabbc");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Pattern 'aaabbc' should yield three states", 3, list.size());

        // first state: 'a' repeated 3 times
        assertEquals('a', getStateChar(list.get(0)));
        assertEquals(3, getStateOccurrences(list.get(0)));

        // second state: 'b' repeated 2 times
        assertEquals('b', getStateChar(list.get(1)));
        assertEquals(2, getStateOccurrences(list.get(1)));

        // third state: 'c' repeated 1 time
        assertEquals('c', getStateChar(list.get(2)));
        assertEquals(1, getStateOccurrences(list.get(2)));
    }

    @Test
    public void testTokenizeAllSameCharacter() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("dddd");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("All identical characters should yield a single state", 1, list.size());

        assertEquals('d', getStateChar(list.get(0)));
        assertEquals(4, getStateOccurrences(list.get(0)));
    }

    // -------------------------------------------------------------------------
    // toRegex() tests – behaviour that can be asserted without knowing the
    // internal regex mapping implementation.
    // -------------------------------------------------------------------------

    @Test
    public void testToRegexEmptyPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertNotNull("toRegex() must never return null", regex);
        assertEquals("Empty pattern should produce empty regex", "", regex);
    }

    @Test
    public void testToRegexSingleLiteral() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("X");
        String regex = util.toRegex();
        assertNotNull(regex);
        // For a single literal character the mapper will at least produce a
        // non‑empty pattern (e.g. "X" or a character class).  We assert that the
        // length is greater than zero and that the regex contains the literal
        // character (most implementations do this).
        assertTrue("Regex for single literal should contain the literal character",
                regex.contains("X"));
        assertTrue("Regex should not be empty", regex.length() > 0);
    }

    @Test
    public void testToRegexTypicalDatePattern() {
        // A typical SimpleDateFormat pattern – we do not assert the exact regex,
        // only that the result is non‑null, non‑empty and that it contains at
        // least one digit character class (\\d) because date fields are numeric.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        String regex = util.toRegex();
        assertNotNull(regex);
        assertFalse("Regex should not be empty for a non‑empty pattern", regex.isEmpty());
        // Most implementations translate year/month/day to digit groups.
        assertThat("Regex for a date pattern should contain a digit class",
                regex, Matchers.containsString("\\d"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullPattern() {
        // The constructor stores the pattern and immediately accesses its length,
        // therefore a null argument must result in NPE.
        new DatePatternToRegexUtil(null);
    }

    // -------------------------------------------------------------------------
    // Defensive test – ensure that the internal CharSequenceState objects are
    // immutable after tokenisation (i.e. further modifications of the original
    // pattern string do not affect already created states).  Since strings are
    // immutable, we simply verify that calling tokenize() twice yields identical
    // results.
    // -------------------------------------------------------------------------

    @Test
    public void testTokenizeIdempotent() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("abbbcc");
        List<CharSequenceState> first = invokeTokenize(util);
        List<CharSequenceState> second = invokeTokenize(util);
        assertEquals("Both tokenisation runs should produce the same number of states",
                first.size(), second.size());

        for (int i = 0; i < first.size(); i++) {
            assertEquals(getStateChar(first.get(i)), getStateChar(second.get(i)));
            assertEquals(getStateOccurrences(first.get(i)), getStateOccurrences(second.get(i)));
        }
    }
}

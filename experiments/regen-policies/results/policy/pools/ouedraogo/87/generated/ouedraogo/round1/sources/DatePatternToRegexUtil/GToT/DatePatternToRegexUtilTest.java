package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link DatePatternToRegexUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with normal, empty and {@code null} patterns.</li>
 *   <li>Basic behaviour of {@code toRegex()} (non‑null, empty output for empty pattern).</li>
 *   <li>Internal tokenisation logic via reflection – verifies that the pattern is split
 *       into the expected {@link CharSequenceState} objects and that occurrence counting works.</li>
 *   <li>Edge‑case patterns such as a single character, repeated characters and mixed literals.</li>
 * </ul>
 *
 * No mocking is used – all objects are created through their public constructors as required.
 */
public class DatePatternToRegexUtilTest {

    /**
     * Helper that uses reflection to call the private {@code tokenize()} method.
     *
     * @param util the instance to invoke on
     * @return the list returned by {@code tokenize()}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /**
     * Verify that a typical date pattern can be instantiated and that {@code toRegex()}
     * returns a non‑null string (the exact content depends on the internal mapper, which
     * is not part of the public contract of this utility class).
     */
    @Test
    public void testToRegexTypicalPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        String regex = util.toRegex();
        assertNotNull("toRegex() must never return null", regex);
        // The regex should contain at least one digit placeholder, but we only assert non‑emptiness.
        assertFalse("Regex for a non‑empty pattern should not be empty", regex.isEmpty());
    }

    /**
     * An empty pattern should result in an empty regex string.
     */
    @Test
    public void testToRegexEmptyPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertEquals("Empty pattern must produce empty regex", "", regex);
    }

    /**
     * Passing {@code null} to the constructor must throw a {@link NullPointerException}
     * because the implementation dereferences the argument immediately.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullPattern() {
        new DatePatternToRegexUtil(null);
    }

    /**
     * Tokenisation of a pattern consisting of a single character should produce a list
     * with exactly one {@link CharSequenceState} whose occurrence count is 1.
     */
    @Test
    public void testTokenizeSingleCharacter() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("X");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Single character pattern should yield one token", 1, list.size());

        CharSequenceState state = list.get(0);
        // Use reflection to read the private fields of CharSequenceState
        java.lang.reflect.Field cField = CharSequenceState.class.getDeclaredField("c");
        java.lang.reflect.Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        cField.setAccessible(true);
        occField.setAccessible(true);
        assertEquals('X', cField.getChar(state));
        assertEquals(1, occField.getInt(state));
    }

    /**
     * Tokenisation of a pattern with repeated characters (e.g. "aaabbb") must collapse
     * consecutive identical characters into a single {@link CharSequenceState} with the
     * correct occurrence count.
     */
    @Test
    public void testTokenizeRepeatedCharacters() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("aaabbb");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Pattern \"aaabbb\" should be tokenised into two states", 2, list.size());

        CharSequenceState first = list.get(0);
        CharSequenceState second = list.get(1);

        java.lang.reflect.Field cField = CharSequenceState.class.getDeclaredField("c");
        java.lang.reflect.Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        cField.setAccessible(true);
        occField.setAccessible(true);

        assertEquals('a', cField.getChar(first));
        assertEquals(3, occField.getInt(first));

        assertEquals('b', cField.getChar(second));
        assertEquals(3, occField.getInt(second));
    }

    /**
     * A mixed pattern (e.g. "yyyy-MM-dd") should be tokenised into the correct number of
     * states respecting both repeated and non‑repeated characters.
     */
    @Test
    public void testTokenizeMixedPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        List<CharSequenceState> list = invokeTokenize(util);
        // Expected tokens: 'y'(4), '-'(1), 'M'(2), '-'(1), 'd'(2)
        assertEquals("Mixed pattern should yield five tokens", 5, list.size());

        java.lang.reflect.Field cField = CharSequenceState.class.getDeclaredField("c");
        java.lang.reflect.Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        cField.setAccessible(true);
        occField.setAccessible(true);

        // token 0: 'y' x4
        CharSequenceState t0 = list.get(0);
        assertEquals('y', cField.getChar(t0));
        assertEquals(4, occField.getInt(t0));

        // token 1: '-' x1
        CharSequenceState t1 = list.get(1);
        assertEquals('-', cField.getChar(t1));
        assertEquals(1, occField.getInt(t1));

        // token 2: 'M' x2
        CharSequenceState t2 = list.get(2);
        assertEquals('M', cField.getChar(t2));
        assertEquals(2, occField.getInt(t2));

        // token 3: '-' x1
        CharSequenceState t3 = list.get(3);
        assertEquals('-', cField.getChar(t3));
        assertEquals(1, occField.getInt(t3));

        // token 4: 'd' x2
        CharSequenceState t4 = list.get(4);
        assertEquals('d', cField.getChar(t4));
        assertEquals(2, occField.getInt(t4));
    }
}

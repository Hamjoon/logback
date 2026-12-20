package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link DatePatternToRegexUtil}.
 *
 * The tests focus on the two public behaviours of the class:
 *
 * <ul>
 *   <li>{@link DatePatternToRegexUtil#toRegex()} – the only public method that
 *       produces a result visible to callers.</li>
 *   <li>The private {@code tokenize()} helper – exercised via reflection so that
 *       we can verify the internal grouping logic (consecutive identical
 *       characters are collapsed into a single {@link CharSequenceState}
 *       with an occurrence count).</li>
 * </ul>
 *
 * Because {@code CharSequenceToRegexMapper} is a concrete class with no public
 * API shown, the only deterministic case for {@code toRegex()} is when the
 * input pattern is empty – the method will never invoke the mapper and must
 * return the empty string.  For non‑empty patterns we assert that the method
 * completes without throwing an exception.
 *
 * The {@code CharSequenceState} class does not expose any getters, so we use
 * reflection to read its private fields.  The test does not rely on the exact
 * field names; it discovers the {@code char} field and the integer occurrence
 * field dynamically.
 */
public class DatePatternToRegexUtilTest {

    /**
     * Helper that invokes the private {@code tokenize()} method via reflection
     * and returns the resulting list.
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /**
     * Extracts the character stored in a {@link CharSequenceState} instance.
     * The method looks for the first {@code char} field (including private
     * ones) and returns its value.
     */
    private char getCharFromState(Object state) throws Exception {
        for (Field f : state.getClass().getDeclaredFields()) {
            if (f.getType() == char.class) {
                f.setAccessible(true);
                return f.getChar(state);
            }
        }
        fail("No char field found in CharSequenceState");
        return 0; // unreachable
    }

    /**
     * Extracts the occurrence count stored in a {@link CharSequenceState}
     * instance.  The method looks for the first {@code int} field (excluding
     * static fields) and returns its value.
     */
    private int getOccurrencesFromState(Object state) throws Exception {
        for (Field f : state.getClass().getDeclaredFields()) {
            if (f.getType() == int.class && !Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return f.getInt(state);
            }
        }
        fail("No int (occurrence) field found in CharSequenceState");
        return 0; // unreachable
    }

    // -----------------------------------------------------------------
    // Tests for the private tokenize() method
    // -----------------------------------------------------------------

    @Test
    public void testTokenize_SingleCharacter() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("a");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Expected exactly one token", 1, list.size());

        CharSequenceState token = list.get(0);
        assertEquals('a', getCharFromState(token));
        assertEquals(1, getOccurrencesFromState(token));
    }

    @Test
    public void testTokenize_RepeatedCharacter() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("zzz");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("All identical characters should be collapsed into one token", 1, list.size());

        CharSequenceState token = list.get(0);
        assertEquals('z', getCharFromState(token));
        assertEquals(3, getOccurrencesFromState(token));
    }

    @Test
    public void testTokenize_MixedPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("abccdddddE");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Mixed pattern should produce correct number of tokens", 5, list.size());

        // token 0: 'a' x1
        assertEquals('a', getCharFromState(list.get(0)));
        assertEquals(1, getOccurrencesFromState(list.get(0)));

        // token 1: 'b' x1
        assertEquals('b', getCharFromState(list.get(1)));
        assertEquals(1, getOccurrencesFromState(list.get(1)));

        // token 2: 'c' x2
        assertEquals('c', getCharFromState(list.get(2)));
        assertEquals(2, getOccurrencesFromState(list.get(2)));

        // token 3: 'd' x5
        assertEquals('d', getCharFromState(list.get(3)));
        assertEquals(5, getOccurrencesFromState(list.get(3)));

        // token 4: 'E' x1
        assertEquals('E', getCharFromState(list.get(4)));
        assertEquals(1, getOccurrencesFromState(list.get(4)));
    }

    @Test
    public void testTokenize_EmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        List<CharSequenceState> list = invokeTokenize(util);
        assertTrue("Empty pattern should yield an empty token list", list.isEmpty());
    }

    // -----------------------------------------------------------------
    // Tests for the public toRegex() method
    // -----------------------------------------------------------------

    @Test
    public void testToRegex_EmptyPattern_ReturnsEmptyString() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertEquals("Empty pattern must result in empty regex", "", regex);
    }

    @Test
    public void testToRegex_NonEmptyPattern_DoesNotThrow() {
        // The exact regex is implementation‑dependent (it relies on CharSequenceToRegexMapper),
        // therefore we only verify that the method completes without exception.
        String[] patterns = {
                "yyyy-MM-dd",
                "HH:mm:ss.SSS",
                "yyyyMMddHHmmssZ",
                "EEE, dd MMM yyyy HH:mm:ss Z",
                "'literal'yyyy"
        };
        for (String pattern : patterns) {
            DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
            try {
                String regex = util.toRegex();
                assertNotNull("Regex should never be null", regex);
                // At least ensure the result is a non‑empty string for non‑empty patterns.
                assertFalse("Regex for non‑empty pattern should not be empty", regex.isEmpty());
            } catch (Exception e) {
                fail("toRegex() threw an exception for pattern '" + pattern + "': " + e);
            }
        }
    }

    @Test
    public void testToRegex_PatternWithOnlyRepeatedChars() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("MMMMM");
        // The method should not fail; we only check that a string is returned.
        String regex = util.toRegex();
        assertNotNull(regex);
        assertFalse(regex.isEmpty());
    }
}

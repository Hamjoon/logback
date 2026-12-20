package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class DatePatternToRegexUtilTest {

    private DatePatternToRegexUtil util;

    /** 
     * 1. Extract and list all public methods (including signatures):
     *    - public DatePatternToRegexUtil(String datePattern)
     *    - public String toRegex()
     */

    /** 
     * 2. Basic test for the constructor – null argument should cause NPE.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullPattern_ThrowsNPE() {
        new DatePatternToRegexUtil(null);
    }

    /** 
     * 3. Basic test for toRegex() with an empty pattern – should return an empty string.
     */
    @Test
    public void testToRegex_EmptyPattern_ReturnsEmptyString() {
        util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertNotNull("Regex should not be null", regex);
        assertEquals("Empty pattern must produce empty regex", "", regex);
    }

    /** 
     * 4. Edge‑case test for toRegex() with a normal pattern.
     *    We cannot know the exact regex because CharSequenceToRegexMapper’s
     *    implementation is not visible, but we can assert that the method
     *    returns a non‑null, non‑empty string and does not throw.
     */
    @Test
    public void testToRegex_NonEmptyPattern_ReturnsNonEmptyString() {
        util = new DatePatternToRegexUtil("yyyy-MM-dd");
        String regex = util.toRegex();
        assertNotNull("Regex should not be null", regex);
        assertFalse("Regex for a non‑empty pattern should not be empty", regex.isEmpty());
    }

    /** 
     * 5. Identify edge cases for the private tokenize() method:
     *    - Empty pattern → empty list
     *    - Pattern with consecutive identical characters → they must be grouped.
     *    - Pattern with alternating characters → each character becomes its own group.
     *    We use reflection to invoke the private method and to inspect the
     *    CharSequenceState objects.
     */
    private List<CharSequenceState> invokeTokenize(String pattern) throws Exception {
        DatePatternToRegexUtil instance = new DatePatternToRegexUtil(pattern);
        Method tokenize = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenize.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<CharSequenceState> result = (List<CharSequenceState>) tokenize.invoke(instance);
        return result;
    }

    private char getCharFromState(CharSequenceState state) throws Exception {
        Field cField = CharSequenceState.class.getDeclaredField("c");
        cField.setAccessible(true);
        return cField.getChar(state);
    }

    /** 
     * 6. Test tokenize() with an empty pattern – should return an empty list.
     */
    @Test
    public void testTokenize_EmptyPattern_ReturnsEmptyList() throws Exception {
        List<CharSequenceState> tokens = invokeTokenize("");
        assertNotNull("Token list must not be null", tokens);
        assertTrue("Token list for empty pattern must be empty", tokens.isEmpty());
    }

    /** 
     * 7. Test tokenize() with a pattern that has runs of the same character.
     *    Pattern: "aaabbbcc"
     *    Expected groups: ['a','b','c'] → 3 groups.
     */
    @Test
    public void testTokenize_GroupingOfConsecutiveChars() throws Exception {
        List<CharSequenceState> tokens = invokeTokenize("aaabbbcc");
        assertEquals("There should be three token groups", 3, tokens.size());

        char first = getCharFromState(tokens.get(0));
        char second = getCharFromState(tokens.get(1));
        char third = getCharFromState(tokens.get(2));

        assertEquals('a', first);
        assertEquals('b', second);
        assertEquals('c', third);
    }

    /** 
     * 8. Test tokenize() with alternating characters – each character should be its own group.
     *    Pattern: "abc"
     */
    @Test
    public void testTokenize_AlternatingChars_EachIsSeparateGroup() throws Exception {
        List<CharSequenceState> tokens = invokeTokenize("abc");
        assertEquals("Three distinct characters should produce three groups", 3, tokens.size());

        assertEquals('a', getCharFromState(tokens.get(0)));
        assertEquals('b', getCharFromState(tokens.get(1)));
        assertEquals('c', getCharFromState(tokens.get(2)));
    }

    /** 
     * 9. Verify that toRegex() does not unexpectedly fail when the pattern consists
     *    solely of literal characters that are not date‑format symbols (e.g., punctuation).
     */
    @Test
    public void testToRegex_PatternWithOnlyLiterals() {
        util = new DatePatternToRegexUtil("!@#$%^&*()");
        String regex = util.toRegex();
        assertNotNull(regex);
        // The exact content is mapper‑dependent; we only assert non‑null.
    }

    /** 
     * 10. Verify that a pattern containing a single character does not cause errors.
     */
    @Test
    public void testToRegex_SingleCharacterPattern() {
        util = new DatePatternToRegexUtil("x");
        String regex = util.toRegex();
        assertNotNull(regex);
        assertFalse(regex.isEmpty());
    }
}

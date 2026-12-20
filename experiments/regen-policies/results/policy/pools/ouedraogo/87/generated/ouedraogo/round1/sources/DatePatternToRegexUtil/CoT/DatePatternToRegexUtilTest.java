package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class DatePatternToRegexUtilTest {

    private Method tokenizeMethod;

    @Before
    public void setUp() throws Exception {
        // Retrieve the private tokenize() method via reflection once for all tests
        tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
    }

    /**
     * Helper that invokes the private {@code tokenize()} method on the given instance.
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    // -----------------------------------------------------------------------
    //  Public method signatures extraction (manual verification)
    // -----------------------------------------------------------------------
    // 1. public DatePatternToRegexUtil(String datePattern)
    // 2. public String toRegex()

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToRegex_WithEmptyPattern_ShouldReturnEmptyString() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertNotNull("Resulting regex must not be null", regex);
        assertEquals("Empty pattern should yield empty regex", "", regex);
    }

    @Test
    public void testToRegex_WithSimplePattern_ShouldReturnNonNull() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        String regex = util.toRegex();
        assertNotNull("Resulting regex must not be null", regex);
        // We cannot assert the exact regex because the mapper implementation is external.
        // However, the regex should contain at least one character class (e.g., '\\d') or literals.
        assertTrue("Regex should not be empty for a non‑empty pattern", regex.length() > 0);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_WithNullPattern_ShouldThrowNPE() {
        new DatePatternToRegexUtil(null);
    }

    // -----------------------------------------------------------------------
    //  Tokenize private method edge‑case tests (via reflection)
    // -----------------------------------------------------------------------

    @Test
    public void testTokenize_WithEmptyPattern_ShouldReturnEmptyList() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        List<CharSequenceState> list = invokeTokenize(util);
        assertNotNull("Token list must not be null", list);
        assertTrue("Empty pattern should produce an empty token list", list.isEmpty());
    }

    @Test
    public void testTokenize_WithSingleCharacterPattern_ShouldReturnOneToken() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("a");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Pattern \"a\" should yield exactly one token", 1, list.size());
    }

    @Test
    public void testTokenize_WithRepeatedSameCharacter_ShouldReturnOneToken() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("aaaaa");
        List<CharSequenceState> list = invokeTokenize(util);
        assertEquals("Repeated same character should be collapsed into a single token", 1, list.size());
    }

    @Test
    public void testTokenize_WithAlternatingCharacters_ShouldReturnCorrectTokenCount() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("ababa");
        List<CharSequenceState> list = invokeTokenize(util);
        // Expected token sequence: a, b, a, b, a => 5 tokens
        assertEquals("Alternating characters should yield a token for each character", 5, list.size());
    }

    @Test
    public void testTokenize_WithGroupedRuns_ShouldReturnRunCount() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("aaabbbcc");
        List<CharSequenceState> list = invokeTokenize(util);
        // Expected runs: "aaa", "bbb", "cc" => 3 tokens
        assertEquals("Pattern with grouped runs should yield one token per run", 3, list.size());
    }

    // -----------------------------------------------------------------------
    //  Additional edge cases for toRegex (ensuring no unexpected exceptions)
    // -----------------------------------------------------------------------

    @Test
    public void testToRegex_WithOnlyLiteralCharacters_ShouldNotThrow() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("XYZ");
        // The mapper may treat literals specially; we only assert that no exception propagates.
        String regex = util.toRegex();
        assertNotNull(regex);
    }

    @Test
    public void testToRegex_WithSpecialRegexMetaCharactersInPattern_ShouldNotThrow() {
        // Characters like '.' and '*' are valid literals in a date pattern and should be escaped by the mapper.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy.MM.dd*HH:mm");
        String regex = util.toRegex();
        assertNotNull(regex);
        // Ensure the method completes without throwing; exact content is mapper‑dependent.
        assertTrue("Resulting regex should have length greater than zero", regex.length() > 0);
    }
}

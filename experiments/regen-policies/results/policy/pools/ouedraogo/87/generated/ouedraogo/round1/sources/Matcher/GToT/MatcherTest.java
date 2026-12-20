package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class MatcherTest {

    private Matcher matcher;

    @Before
    public void setUp() {
        matcher = new Matcher();
    }

    /* ----------------------------------------------------------------------
     *  1.  Simple getters / setters
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetAndGetRegex() {
        String regex = "foo.*bar";
        matcher.setRegex(regex);
        assertEquals(regex, matcher.getRegex());
    }

    @Test
    public void testSetAndGetName() {
        String name = "myMatcher";
        matcher.setName(name);
        assertEquals(name, matcher.getName());
    }

    @Test
    public void testSetAndGetCaseSensitive() {
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive());
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive());
    }

    @Test
    public void testSetAndGetCanonEq() {
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq());
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq());
    }

    @Test
    public void testSetAndGetUnicodeCase() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase());
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase());
    }

    /* ----------------------------------------------------------------------
     *  2.  Life‑cycle tests (start / stop / isStarted)
     * ---------------------------------------------------------------------- */
    @Test
    public void testStartWithoutNameShouldNotStart() {
        matcher.setRegex(".*");
        matcher.start();               // name is still null
        assertFalse("Matcher must not start without a name", matcher.isStarted());
    }

    @Test
    public void testStartWithValidRegexAndName() {
        matcher.setName("valid");
        matcher.setRegex("hello");
        matcher.start();
        assertTrue("Matcher should be started", matcher.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexShouldLeaveNotStarted() {
        matcher.setName("invalid");
        matcher.setRegex("(");          // malformed regex
        matcher.start();
        assertFalse("Matcher must not be started when regex is invalid", matcher.isStarted());
    }

    @Test(expected = NullPointerException.class)
    public void testStartWithNullRegexThrowsNPE() {
        matcher.setName("nullRegex");
        matcher.setRegex(null);
        matcher.start();               // NPE from Pattern.compile(null)
    }

    @Test
    public void testStopResetsStartedFlag() {
        matcher.setName("toStop");
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted());
        matcher.stop();
        assertFalse(matcher.isStarted());
    }

    /* ----------------------------------------------------------------------
     *  3.  matches(...) basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testMatchesWhenStartedAndInputMatches() throws EvaluationException {
        matcher.setName("matchTrue");
        matcher.setRegex("a+b+");
        matcher.start();
        assertTrue(matcher.matches("aaabbb"));
    }

    @Test
    public void testMatchesWhenStartedAndInputDoesNotMatch() throws EvaluationException {
        matcher.setName("matchFalse");
        matcher.setRegex("^\\d{3}$");   // exactly three digits
        matcher.start();
        assertFalse(matcher.matches("12"));
    }

    @Test
    public void testMatchesWhenNotStartedThrowsEvaluationException() {
        matcher.setName("notStarted");
        matcher.setRegex(".*");
        // deliberately do NOT call start()
        try {
            matcher.matches("anything");
            fail("Expected EvaluationException because matcher is not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [.*] not started", e.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testMatchesWithNullInputThrowsNPE() throws EvaluationException {
        matcher.setName("nullInput");
        matcher.setRegex(".*");
        matcher.start();
        matcher.matches(null);          // Pattern.matcher(null) throws NPE
    }

    /* ----------------------------------------------------------------------
     *  4.  Flag‑related edge cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testCaseInsensitiveMatch() throws EvaluationException {
        matcher.setName("ci");
        matcher.setRegex("abc");
        matcher.setCaseSensitive(false);   // turn off case sensitivity
        matcher.start();
        assertTrue("Should match regardless of case", matcher.matches("ABC"));
    }

    @Test
    public void testUnicodeCaseInsensitiveMatch() throws EvaluationException {
        // The Turkish dotted capital I (İ) vs small i (i) demonstrates Unicode case handling.
        matcher.setName("unicode");
        matcher.setRegex("İ");               // capital dotted I
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue("Unicode case should allow matching of 'i' with 'İ'", matcher.matches("i"));
    }

    @Test
    public void testCanonEqMatchWithDecomposedCharacters() throws EvaluationException {
        // é can be represented as '\u00E9' (composed) or 'e' + '\u0301' (decomposed)
        matcher.setName("canonEq");
        matcher.setRegex("\u00E9");         // composed é
        matcher.setCanonEq(true);
        matcher.start();
        String decomposed = "e\u0301";       // e + combining acute accent
        assertTrue("CanonEq should treat composed and decomposed forms as equal", matcher.matches(decomposed));
    }

    @Test
    public void testEmptyRegexMatchesAnything() throws EvaluationException {
        matcher.setName("emptyRegex");
        matcher.setRegex("");               // empty pattern matches at every position
        matcher.start();
        assertTrue(matcher.matches("anything"));
        assertTrue(matcher.matches(""));
    }

    /* ----------------------------------------------------------------------
     *  5.  Combined flag scenario (case‑insensitive + unicode + canonEq)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCombinedFlagsBehaviour() throws EvaluationException {
        // Regex that matches the Greek sigma in any case, using Unicode case folding
        matcher.setName("combined");
        matcher.setRegex("[\\u03C3\\u03C2]"); // small sigma or final sigma
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(true);
        matcher.setCanonEq(true);
        matcher.start();

        // Upper‑case sigma should also match
        assertTrue(matcher.matches("\u03A3")); // Capital sigma
        // Final sigma should match as well
        assertTrue(matcher.matches("\u03C2"));
    }
}

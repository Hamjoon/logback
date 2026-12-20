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

    // -----------------------------------------------------------------
    // Simple getters / setters
    // -----------------------------------------------------------------
    @Test
    public void testGetSetName() {
        assertNull(matcher.getName());
        matcher.setName("testMatcher");
        assertEquals("testMatcher", matcher.getName());
    }

    @Test
    public void testGetSetRegex() {
        assertNull(matcher.getRegex());
        matcher.setRegex("abc");
        assertEquals("abc", matcher.getRegex());
    }

    @Test
    public void testCaseSensitiveFlag() {
        assertTrue(matcher.isCaseSensitive());
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive());
    }

    @Test
    public void testCanonEqFlag() {
        assertFalse(matcher.isCanonEq());
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq());
    }

    @Test
    public void testUnicodeCaseFlag() {
        assertFalse(matcher.isUnicodeCase());
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase());
    }

    // -----------------------------------------------------------------
    // Life‑cycle tests
    // -----------------------------------------------------------------
    @Test
    public void testStartWithoutNameFails() {
        matcher.setRegex(".*");
        matcher.start();                     // name is still null
        assertFalse("Matcher should not be started when name is missing", matcher.isStarted());
    }

    @Test
    public void testStartWithInvalidRegex() {
        matcher.setName("invalidRegex");
        matcher.setRegex("[unclosed");
        matcher.start();
        assertFalse("Matcher should not be started when regex is invalid", matcher.isStarted());
    }

    @Test
    public void testStartAndStop() {
        matcher.setName("simple");
        matcher.setRegex(".*");
        matcher.start();
        assertTrue("Matcher should be started after successful start()", matcher.isStarted());

        matcher.stop();
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());
    }

    // -----------------------------------------------------------------
    // matches() behaviour when not started
    // -----------------------------------------------------------------
    @Test
    public void testMatchesThrowsWhenNotStarted() {
        matcher.setName("noStart");
        matcher.setRegex("test");
        try {
            matcher.matches("test");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertTrue(e.getMessage().contains("not started"));
        }
    }

    // -----------------------------------------------------------------
    // Matching behaviour – case sensitivity
    // -----------------------------------------------------------------
    @Test
    public void testMatchesCaseSensitive() throws EvaluationException {
        matcher.setName("caseSensitive");
        matcher.setRegex("AbC");
        matcher.setCaseSensitive(true);
        matcher.setRegex("AbC");
        matcher.start();

        assertTrue(matcher.matches("123AbC456"));
        assertFalse(matcher.matches("123abc456"));
    }

    @Test
    public void testMatchesCaseInsensitive() throws EvaluationException {
        matcher.setName("caseInsensitive");
        matcher.setRegex("AbC");
        matcher.setCaseSensitive(false);   // enable CASE_INSENSITIVE flag
        matcher.start();

        assertTrue(matcher.matches("123abc456"));
        assertTrue(matcher.matches("123ABC456"));
        assertTrue(matcher.matches("123AbC456"));
    }

    // -----------------------------------------------------------------
    // Matching behaviour – canonEq flag
    // -----------------------------------------------------------------
    @Test
    public void testMatchesWithCanonEq() throws EvaluationException {
        // 'é' can be represented as U+00E9 (precomposed) or as 'e' + COMBINING ACUTE (U+0301)
        String composed = "\u00E9";                // é
        String decomposed = "e\u0301";             // e + ́

        matcher.setName("canonEq");
        matcher.setRegex(composed);
        matcher.setCanonEq(false);
        matcher.start();

        // Without CANON_EQ the two forms are NOT considered equal
        assertTrue(matcher.matches(composed));
        assertFalse(matcher.matches(decomposed));

        // Restart with canonEq enabled
        matcher.stop();
        matcher.setCanonEq(true);
        matcher.start();

        assertTrue(matcher.matches(composed));
        assertTrue(matcher.matches(decomposed));
    }

    // -----------------------------------------------------------------
    // Matching behaviour – unicodeCase flag
    // -----------------------------------------------------------------
    @Test
    public void testMatchesWithUnicodeCase() throws EvaluationException {
        // Greek sigma: normal sigma (σ) and final sigma (ς) are case‑insensitively equal only with UNICODE_CASE
        String normalSigma = "\u03C3";   // σ
        String finalSigma = "\u03C2";    // ς

        matcher.setName("unicodeCase");
        matcher.setRegex(normalSigma);
        matcher.setCaseSensitive(false);   // need CASE_INSENSITIVE
        matcher.setUnicodeCase(false);     // first without UNICODE_CASE
        matcher.start();

        // Without UNICODE_CASE the final sigma is NOT matched
        assertTrue(matcher.matches(normalSigma));
        assertFalse(matcher.matches(finalSigma));

        // Restart with UNICODE_CASE enabled
        matcher.stop();
        matcher.setUnicodeCase(true);
        matcher.start();

        assertTrue(matcher.matches(normalSigma));
        assertTrue(matcher.matches(finalSigma));
    }

    // -----------------------------------------------------------------
    // Comprehensive flag combination test
    // -----------------------------------------------------------------
    @Test
    public void testCombinedFlags() throws EvaluationException {
        // Regex that uses both case‑insensitivity and canonical equivalence
        String regex = "\u00E9"; // é (composed)
        String input = "e\u0301"; // e + combining acute

        matcher.setName("combined");
        matcher.setRegex(regex);
        matcher.setCaseSensitive(false); // CASE_INSENSITIVE
        matcher.setCanonEq(true);
        matcher.start();

        assertTrue("Combined CASE_INSENSITIVE and CANON_EQ should match decomposed form", matcher.matches(input));
    }
}

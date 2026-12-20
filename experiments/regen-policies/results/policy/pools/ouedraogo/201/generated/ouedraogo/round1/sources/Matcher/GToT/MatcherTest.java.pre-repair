package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

public class MatcherTest {

    /* ---------------------------------------------------------------------- */
    /* Helper method to create a Matcher with a given name and regex           */
    private Matcher createMatcher(String name, String regex) {
        Matcher m = new Matcher();
        m.setName(name);
        m.setRegex(regex);
        return m;
    }

    /* --------------------------- Getter / Setter --------------------------- */

    @Test
    public void testSetAndGetRegex() {
        Matcher m = new Matcher();
        String regex = "abc.*";
        m.setRegex(regex);
        assertEquals(regex, m.getRegex());
    }

    @Test
    public void testSetAndGetName() {
        Matcher m = new Matcher();
        String name = "myMatcher";
        m.setName(name);
        assertEquals(name, m.getName());
    }

    @Test
    public void testCaseSensitiveFlag() {
        Matcher m = new Matcher();
        assertTrue(m.isCaseSensitive()); // default true
        m.setCaseSensitive(false);
        assertFalse(m.isCaseSensitive());
    }

    @Test
    public void testCanonEqFlag() {
        Matcher m = new Matcher();
        assertFalse(m.isCanonEq()); // default false
        m.setCanonEq(true);
        assertTrue(m.isCanonEq());
    }

    @Test
    public void testUnicodeCaseFlag() {
        Matcher m = new Matcher();
        assertFalse(m.isUnicodeCase()); // default false
        m.setUnicodeCase(true);
        assertTrue(m.isUnicodeCase());
    }

    /* ------------------------------- Lifecycle ---------------------------- */

    @Test
    public void testStartWithoutNameDoesNotStart() {
        Matcher m = new Matcher();
        m.setRegex(".*");
        // name is left null
        m.start();
        assertFalse("Matcher should not be started when name is missing", m.isStarted());
    }

    @Test
    public void testStartWithNullRegexDoesNotStart() {
        Matcher m = new Matcher();
        m.setName("nullRegexMatcher");
        m.setRegex(null); // this will cause NPE inside Pattern.compile
        m.start();
        assertFalse("Matcher should not be started when regex is null", m.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexDoesNotStart() {
        Matcher m = new Matcher();
        m.setName("invalidRegexMatcher");
        m.setRegex("["); // invalid pattern
        m.start();
        assertFalse("Matcher should not be started when regex is syntactically invalid", m.isStarted());
    }

    @Test
    public void testStartWithValidRegexStartsSuccessfully() {
        Matcher m = createMatcher("validMatcher", "foo");
        m.start();
        assertTrue("Matcher should be started with valid name and regex", m.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = createMatcher("toStop", "bar");
        m.start();
        assertTrue(m.isStarted());
        m.stop();
        assertFalse(m.isStarted());
    }

    /* ------------------------------- matches() ---------------------------- */

    @Test
    public void testMatchesWhenStartedAndPatternFound() throws EvaluationException {
        Matcher m = createMatcher("findTest", "foo");
        m.start();
        assertTrue(m.matches("this is foo bar"));
    }

    @Test
    public void testMatchesWhenStartedAndPatternNotFound() throws EvaluationException {
        Matcher m = createMatcher("noMatch", "xyz");
        m.start();
        assertFalse(m.matches("no matching substring here"));
    }

    @Test(expected = EvaluationException.class)
    public void testMatchesWhenNotStartedThrowsEvaluationException() throws EvaluationException {
        Matcher m = createMatcher("notStarted", "abc");
        // deliberately do NOT call start()
        m.matches("abc");
    }

    @Test
    public void testMatchesWithNullInputThrowsNullPointerException() {
        Matcher m = createMatcher("nullInput", "abc");
        m.start();
        try {
            m.matches(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException npe) {
            // expected
        } catch (EvaluationException e) {
            fail("Did not expect EvaluationException");
        }
    }

    @Test
    public void testCaseInsensitiveMatching() throws EvaluationException {
        Matcher m = createMatcher("caseInsensitive", "ABC");
        m.setCaseSensitive(false); // enable CASE_INSENSITIVE
        m.start();
        assertTrue("Should match ignoring case", m.matches("abc"));
    }

    @Test
    public void testCaseSensitiveDefaultDoesNotIgnoreCase() throws EvaluationException {
        Matcher m = createMatcher("caseSensitive", "ABC");
        // default caseSensitive = true
        m.start();
        assertFalse("Should not match when case differs and caseSensitive is true", m.matches("abc"));
    }

    @Test
    public void testUnicodeCaseMatching() throws EvaluationException {
        // The Kelvin sign (K, U+212A) is case‑insensitively equivalent to 'k'
        Matcher m = createMatcher("unicodeCase", "\u212A");
        m.setCaseSensitive(false);
        m.setUnicodeCase(true);
        m.start();
        assertTrue("Unicode case flag should allow matching of 'k' with Kelvin sign", m.matches("k"));
    }

    @Test
    public void testCanonEqFlagDoesNotPreventMatching() throws EvaluationException {
        // Using a composed character (e) with acute accent: é (U+00E9)
        // Its decomposed form is e + ́ (U+0301). With CANON_EQ both should match.
        Matcher m = createMatcher("canonEq", "\u00E9");
        m.setCanonEq(true);
        m.start();
        assertTrue("With CANON_EQ, should match decomposed form", m.matches("\u0065\u0301"));
    }

    /* --------------------------- Combined Flag Tests ---------------------- */

    @Test
    public void testCombinedFlagsCaseInsensitiveAndUnicodeCase() throws EvaluationException {
        // The Greek sigma has two lowercase forms: σ (U+03C3) and ς (U+03C2)
        // With CASE_INSENSITIVE + UNICODE_CASE, both should match uppercase Σ (U+03A3)
        Matcher m = createMatcher("combinedFlags", "\u03A3");
        m.setCaseSensitive(false);
        m.setUnicodeCase(true);
        m.start();
        assertTrue(m.matches("\u03C3")); // normal sigma
        assertTrue(m.matches("\u03C2")); // final sigma
    }
}

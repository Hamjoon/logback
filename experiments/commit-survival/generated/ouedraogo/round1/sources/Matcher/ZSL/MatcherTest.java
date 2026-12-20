package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;

import static org.junit.Assert.*;

public class MatcherTest {

    /** Helper to create a Matcher with a name and a regex */
    private Matcher createMatcher(String name, String regex) {
        Matcher m = new Matcher();
        m.setName(name);
        m.setRegex(regex);
        return m;
    }

    @Test
    public void testGettersAndSetters() {
        Matcher m = new Matcher();
        m.setName("testMatcher");
        m.setRegex("\\d+");
        m.setCaseSensitive(false);
        m.setCanonEq(true);
        m.setUnicodeCase(true);

        assertEquals("testMatcher", m.getName());
        assertEquals("\\d+", m.getRegex());
        assertFalse(m.isCaseSensitive());
        assertTrue(m.isCanonEq());
        assertTrue(m.isUnicodeCase());
    }

    @Test
    public void testStartWithoutNameDoesNotStart() {
        Matcher m = new Matcher();
        m.setRegex(".*"); // regex is set but name is missing
        m.start();
        assertFalse("Matcher should not be started when name is missing", m.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexDoesNotStart() {
        Matcher m = createMatcher("invalidRegex", "("); // '(' is an invalid regex
        m.start();
        assertFalse("Matcher should not be started with an invalid regex", m.isStarted());

        // Since start failed, matches should throw EvaluationException
        try {
            m.matches("any input");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // expected
        }
    }

    @Test
    public void testMatchesWhenStarted() throws EvaluationException {
        Matcher m = createMatcher("simple", "foo");
        m.start();
        assertTrue(m.isStarted());

        assertTrue("Input containing the pattern should match", m.matches("foobar"));
        assertFalse("Input not containing the pattern should not match", m.matches("bar"));
    }

    @Test
    public void testMatchesThrowsWhenNotStarted() {
        Matcher m = createMatcher("notStarted", "test");
        // deliberately do NOT call start()
        try {
            m.matches("test");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // expected
        }
    }

    @Test
    public void testCaseSensitiveFlag() throws EvaluationException {
        // caseSensitive = true (default)
        Matcher caseSensitiveMatcher = createMatcher("caseSensitive", "abc");
        caseSensitiveMatcher.start();
        assertTrue(caseSensitiveMatcher.isCaseSensitive());
        assertFalse("Upper‑case input should not match when caseSensitive is true",
                caseSensitiveMatcher.matches("ABC"));

        // caseSensitive = false
        Matcher caseInsensitiveMatcher = createMatcher("caseInsensitive", "abc");
        caseInsensitiveMatcher.setCaseSensitive(false);
        caseInsensitiveMatcher.start();
        assertFalse(caseInsensitiveMatcher.isCaseSensitive());
        assertTrue("Upper‑case input should match when caseSensitive is false",
                caseInsensitiveMatcher.matches("ABC"));
    }

    @Test
    public void testUnicodeCaseFlag() throws EvaluationException {
        // The Kelvin sign (K, U+212A) is case‑insensitively equivalent to 'k' only when UNICODE_CASE is enabled
        String kelvinRegex = "\u212A"; // K
        Matcher withoutUnicode = createMatcher("withoutUnicode", kelvinRegex);
        withoutUnicode.setCaseSensitive(false); // enable case‑insensitive matching
        withoutUnicode.start();
        // Without UNICODE_CASE, the match should fail
        assertFalse("Without UNICODE_CASE, 'k' should not match the Kelvin sign",
                withoutUnicode.matches("k"));

        // Enable UNICODE_CASE
        Matcher withUnicode = createMatcher("withUnicode", kelvinRegex);
        withUnicode.setCaseSensitive(false);
        withUnicode.setUnicodeCase(true);
        withUnicode.start();
        assertTrue("With UNICODE_CASE, 'k' should match the Kelvin sign",
                withUnicode.matches("k"));
    }

    @Test
    public void testCanonEqFlag() throws EvaluationException {
        // Using a composed character (é) and its decomposed form (e + ́)
        String composed = "\u00E9";          // é (U+00E9)
        String decomposed = "e\u0301";       // e + ◌́ (U+0301)

        // Without CANON_EQ, the pattern should NOT match the decomposed form
        Matcher withoutCanon = createMatcher("withoutCanon", composed);
        withoutCanon.start();
        assertFalse("Without CANON_EQ, decomposed form should not match composed regex",
                withoutCanon.matches(decomposed));

        // With CANON_EQ, the match should succeed
        Matcher withCanon = createMatcher("withCanon", composed);
        withCanon.setCanonEq(true);
        withCanon.start();
        assertTrue("With CANON_EQ, decomposed form should match composed regex",
                withCanon.matches(decomposed));
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = createMatcher("toStop", ".*");
        m.start();
        assertTrue("Matcher should be started after start()", m.isStarted());

        m.stop();
        assertFalse("Matcher should not be started after stop()", m.isStarted());
    }
}

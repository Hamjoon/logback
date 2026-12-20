package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Matcher}.
 *
 * <p>Public API extracted from the source:</p>
 * <ul>
 *   <li>String getRegex()</li>
 *   <li>void setRegex(String)</li>
 *   <li>void start()</li>
 *   <li>void stop()</li>
 *   <li>boolean isStarted()</li>
 *   <li>boolean matches(String) throws EvaluationException</li>
 *   <li>boolean isCanonEq()</li>
 *   <li>void setCanonEq(boolean)</li>
 *   <li>boolean isCaseSensitive()</li>
 *   <li>void setCaseSensitive(boolean)</li>
 *   <li>boolean isUnicodeCase()</li>
 *   <li>void setUnicodeCase(boolean)</li>
 *   <li>String getName()</li>
 *   <li>void setName(String)</li>
 * </ul>
 *
 * The tests below cover:
 * <ul>
 *   <li>Basic getter / setter behaviour.</li>
 *   <li>Lifecycle handling (start / stop / isStarted).</li>
 *   <li>Normal matching functionality.</li>
 *   <li>Case‑insensitive matching.</li>
 *   <li>Unicode‑case and canonical‑equivalence flags (basic smoke tests).</li>
 *   <li>Exception scenarios – matcher not started, invalid regex, null regex.</li>
 *   <li>Edge cases such as empty regex and regex compilation failures.</li>
 * </ul>
 */
public class MatcherTest {

    private Matcher matcher;

    @Before
    public void setUp() {
        matcher = new Matcher();
        // Every Matcher must have a name before it can be started.
        matcher.setName("testMatcher");
    }

    /* ----------------------------------------------------
     *  Getter / Setter tests
     * ---------------------------------------------------- */

    @Test
    public void testGetSetRegex() {
        assertNull(matcher.getRegex());
        matcher.setRegex("abc.*");
        assertEquals("abc.*", matcher.getRegex());
    }

    @Test
    public void testGetSetName() {
        matcher.setName("myMatcher");
        assertEquals("myMatcher", matcher.getName());
    }

    @Test
    public void testCaseSensitiveFlag() {
        assertTrue(matcher.isCaseSensitive()); // default true
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive());
    }

    @Test
    public void testCanonEqFlag() {
        assertFalse(matcher.isCanonEq()); // default false
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq());
    }

    @Test
    public void testUnicodeCaseFlag() {
        assertFalse(matcher.isUnicodeCase()); // default false
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase());
    }

    /* ----------------------------------------------------
     *  Lifecycle tests
     * ---------------------------------------------------- */

    @Test
    public void testStartWithoutNameDoesNotStart() {
        Matcher nameless = new Matcher(); // name stays null
        nameless.setRegex(".*");
        nameless.start();
        assertFalse("Matcher without a name must not start", nameless.isStarted());
    }

    @Test
    public void testStartWithValidRegex() {
        matcher.setRegex("hello");
        matcher.start();
        assertTrue("Matcher should be started with a valid regex", matcher.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        matcher.setRegex("foo");
        matcher.start();
        assertTrue(matcher.isStarted());
        matcher.stop();
        assertFalse(matcher.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexDoesNotStart() {
        matcher.setRegex("[unclosed");
        matcher.start(); // compilation fails, error is logged internally
        assertFalse("Matcher must not be started when regex is invalid", matcher.isStarted());
    }

    @Test
    public void testStartWithNullRegexThrowsNPEAndDoesNotStart() {
        matcher.setRegex(null);
        try {
            matcher.start();
            fail("Expected NullPointerException when compiling a null regex");
        } catch (NullPointerException e) {
            // expected – the Matcher should remain not started
        }
        assertFalse(matcher.isStarted());
    }

    /* ----------------------------------------------------
     *  Matching tests (normal operation)
     * ---------------------------------------------------- */

    @Test
    public void testMatchesWhenStarted() throws EvaluationException {
        matcher.setRegex("abc");
        matcher.start();
        assertTrue(matcher.matches("123abc456"));
        assertFalse(matcher.matches("def"));
    }

    @Test
    public void testMatchesEmptyRegexMatchesAnything() throws EvaluationException {
        matcher.setRegex("");
        matcher.start();
        assertTrue("Empty regex should match any input", matcher.matches("anything"));
    }

    @Test
    public void testMatchesCaseInsensitive() throws EvaluationException {
        matcher.setRegex("abc");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue("Case‑insensitive match should succeed", matcher.matches("ABC"));
    }

    @Test
    public void testMatchesUnicodeCaseFlagDoesNotBreak() throws EvaluationException {
        // Simple smoke test – the flag should be honoured by Pattern.compile
        matcher.setRegex("ß"); // German sharp s
        matcher.setUnicodeCase(true);
        matcher.start();
        // In Unicode case‑insensitive mode, "ß" matches "SS"
        assertTrue(matcher.matches("SS"));
    }

    @Test
    public void testMatchesCanonEqFlagDoesNotBreak() throws EvaluationException {
        // Use a composed character (é) and its decomposed form (e + ́)
        matcher.setRegex("\u00E9"); // é (U+00E9)
        matcher.setCanonEq(true);
        matcher.start();
        assertTrue("Canonical‑equivalence should allow match with decomposed form",
                matcher.matches("\u0065\u0301")); // e + ́
    }

    /* ----------------------------------------------------
     *  Exception handling tests
     * ---------------------------------------------------- */

    @Test
    public void testMatchesWhenNotStartedThrowsEvaluationException() {
        matcher.setRegex("abc");
        // deliberately do NOT call start()
        try {
            matcher.matches("abc");
            fail("Expected EvaluationException because matcher is not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [abc] not started", e.getMessage());
        }
    }

    @Test
    public void testMatchesAfterStopThrowsEvaluationException() throws EvaluationException {
        matcher.setRegex("abc");
        matcher.start();
        matcher.stop();
        try {
            matcher.matches("abc");
            fail("Expected EvaluationException after matcher has been stopped");
        } catch (EvaluationException e) {
            assertEquals("Matcher [abc] not started", e.getMessage());
        }
    }
}

package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link Matcher}.
 *
 * The tests cover:
 * <ul>
 *   <li>property getters / setters</li>
 *   <li>life‑cycle handling (start / stop / isStarted)</li>
 *   <li>error handling when name is missing or regex is invalid</li>
 *   <li>matching logic under various flag combinations:
 *        <ul>
 *          <li>case‑sensitivity</li>
 *          <li>unicode case handling</li>
 *          <li>canonical equivalence</li>
 *        </ul>
 *   </li>
 *   <li>behaviour of {@code matches()} when the matcher is not started</li>
 * </ul>
 *
 * No external mocking of Logback classes is performed except a
 * {@code Mockito.spy} on the concrete {@link Matcher} itself to verify that
 * {@code addError(...)} is invoked.  All other interactions use real
 * objects constructed via the public API.
 */
public class MatcherTest {

    private Matcher matcher;

    @Before
    public void setUp() {
        matcher = new Matcher();
    }

    /* --------------------------------------------------------------
     *  Simple property accessors
     * -------------------------------------------------------------- */
    @Test
    public void testSetAndGetProperties() {
        matcher.setName("myMatcher");
        matcher.setRegex("a*b+");
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);

        assertEquals("myMatcher", matcher.getName());
        assertEquals("a*b+", matcher.getRegex());
        assertFalse(matcher.isCaseSensitive());
        assertTrue(matcher.isCanonEq());
        assertTrue(matcher.isUnicodeCase());
    }

    /* --------------------------------------------------------------
     *  Life‑cycle – start without a name
     * -------------------------------------------------------------- */
    @Test
    public void testStartWithoutNameAddsErrorAndDoesNotStart() {
        Matcher spy = Mockito.spy(new Matcher());
        spy.setRegex(".*"); // a harmless regex

        spy.start(); // name is still null

        // verify that an error was logged
        Mockito.verify(spy).addError("All Matcher objects must be named");
        // matcher must not be marked as started
        assertFalse(spy.isStarted());
    }

    /* --------------------------------------------------------------
     *  Life‑cycle – start with an invalid regex
     * -------------------------------------------------------------- */
    @Test
    public void testStartWithInvalidRegexAddsErrorAndDoesNotStart() {
        Matcher spy = Mockito.spy(new Matcher());
        spy.setName("invalidRegexMatcher");
        spy.setRegex("[unclosed"); // illegal regex

        spy.start();

        // error should contain the problematic regex
        Mockito.verify(spy).addError(Mockito.contains("Failed to compile regex ["));
        assertFalse(spy.isStarted());
    }

    /* --------------------------------------------------------------
     *  Life‑cycle – successful start
     * -------------------------------------------------------------- */
    @Test
    public void testStartWithValidRegexMarksStarted() {
        matcher.setName("validMatcher");
        matcher.setRegex("foo");
        matcher.start();

        assertTrue(matcher.isStarted());
    }

    /* --------------------------------------------------------------
     *  matches() – normal operation
     * -------------------------------------------------------------- */
    @Test
    public void testMatchesWhenStarted() throws EvaluationException {
        matcher.setName("simple");
        matcher.setRegex("abc");
        matcher.start();

        assertTrue(matcher.matches("123abc456"));
        assertFalse(matcher.matches("no match here"));
    }

    /* --------------------------------------------------------------
     *  matches() – not started → EvaluationException
     * -------------------------------------------------------------- */
    @Test
    public void testMatchesWhenNotStartedThrowsException() {
        matcher.setName("unstarted");
        matcher.setRegex("xyz");
        // deliberately NOT calling matcher.start()

        try {
            matcher.matches("xyz");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertThat(e.getMessage(), containsString("Matcher [xyz] not started"));
        }
    }

    /* --------------------------------------------------------------
     *  Case‑insensitive matching
     * -------------------------------------------------------------- */
    @Test
    public void testCaseInsensitiveMatching() throws EvaluationException {
        matcher.setName("caseInsensitive");
        matcher.setRegex("ABC");
        matcher.setCaseSensitive(false); // enables CASE_INSENSITIVE
        matcher.start();

        assertTrue(matcher.matches("abc"));
        assertTrue(matcher.matches("AbC"));
        assertFalse(matcher.matches("ab"));
    }

    /* --------------------------------------------------------------
     *  Unicode‑case matching (requires both CASE_INSENSITIVE and UNICODE_CASE)
     * -------------------------------------------------------------- */
    @Test
    public void testUnicodeCaseMatching() throws EvaluationException {
        // Character LATIN CAPITAL LETTER I WITH DOT ABOVE (U+0130)
        // Lower‑case counterpart is 'i' (U+0069) only when UNICODE_CASE is enabled.
        String capitalIWithDot = "\u0130";
        matcher.setName("unicodeCase");
        matcher.setRegex(capitalIWithDot);
        matcher.setCaseSensitive(false); // adds CASE_INSENSITIVE
        matcher.setUnicodeCase(true);    // adds UNICODE_CASE
        matcher.start();

        assertTrue(matcher.matches("i")); // should match due to Unicode case folding
    }

    @Test
    public void testUnicodeCaseFlagAbsentDoesNotMatch() throws EvaluationException {
        String capitalIWithDot = "\u0130";
        matcher.setName("unicodeCaseMissing");
        matcher.setRegex(capitalIWithDot);
        matcher.setCaseSensitive(false); // only CASE_INSENSITIVE
        matcher.setUnicodeCase(false);   // UNICODE_CASE not set
        matcher.start();

        // Without UNICODE_CASE, 'i' is not considered equivalent to '\u0130'
        assertFalse(matcher.matches("i"));
    }

    /* --------------------------------------------------------------
     *  Canonical equivalence (CANON_EQ)
     * -------------------------------------------------------------- */
    @Test
    public void testCanonEqMatching() throws EvaluationException {
        // Normalised forms:
        //   \u00E9  = LATIN SMALL LETTER E WITH ACUTE
        //   e\u0301 = LATIN SMALL LETTER E + COMBINING ACUTE ACCENT
        String composed = "\u00E9";
        String decomposed = "e\u0301";

        matcher.setName("canonEqMatcher");
        matcher.setRegex(composed);
        matcher.setCanonEq(true);
        matcher.start();

        assertTrue(matcher.matches(decomposed));
    }

    @Test
    public void testCanonEqFlagAbsentDoesNotMatch() throws EvaluationException {
        String composed = "\u00E9";
        String decomposed = "e\u0301";

        matcher.setName("noCanonEqMatcher");
        matcher.setRegex(composed);
        matcher.setCanonEq(false);
        matcher.start();

        assertFalse(matcher.matches(decomposed));
    }

    /* --------------------------------------------------------------
     *  stop() resets the started flag and prevents further matching
     * -------------------------------------------------------------- */
    @Test
    public void testStopResetsStartedFlag() {
        matcher.setName("toBeStopped");
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted());

        matcher.stop();
        assertFalse(matcher.isStarted());
    }

    @Test
    public void testMatchesAfterStopThrowsException() {
        matcher.setName("stoppedMatcher");
        matcher.setRegex("foo");
        matcher.start();
        matcher.stop(); // now not started

        try {
            matcher.matches("foo");
            fail("Expected EvaluationException after matcher was stopped");
        } catch (EvaluationException e) {
            assertThat(e.getMessage(), containsString("Matcher [foo] not started"));
        }
    }
}

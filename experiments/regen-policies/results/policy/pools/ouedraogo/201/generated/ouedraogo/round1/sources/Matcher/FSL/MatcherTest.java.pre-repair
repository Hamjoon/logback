package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link Matcher}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for all configurable properties.</li>
 *   <li>Lifecycle handling (start / stop) including error conditions.</li>
 *   <li>Matching logic with different flag combinations:
 *       <ul>
 *         <li>default (case‑sensitive)</li>
 *         <li>case‑insensitive</li>
 *         <li>canonical equivalence (Unicode composed vs decomposed)</li>
 *         <li>Unicode case folding</li>
 *       </ul>
 *   </li>
 *   <li>Correct exception handling when {@code matches()} is invoked before the matcher is started.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests instantiate real {@link Matcher}
 * objects and rely only on the public API provided in the source snippet.
 */
public class MatcherTest {

    // -------------------------------------------------------------------------
    // Simple getter / setter verification
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetProperties() {
        Matcher m = new Matcher();

        // name
        m.setName("myMatcher");
        assertEquals("myMatcher", m.getName());

        // regex
        m.setRegex("a.*b");
        assertEquals("a.*b", m.getRegex());

        // caseSensitive
        assertTrue(m.isCaseSensitive());
        m.setCaseSensitive(false);
        assertFalse(m.isCaseSensitive());

        // canonEq
        assertFalse(m.isCanonEq());
        m.setCanonEq(true);
        assertTrue(m.isCanonEq());

        // unicodeCase
        assertFalse(m.isUnicodeCase());
        m.setUnicodeCase(true);
        assertTrue(m.isUnicodeCase());
    }

    // -------------------------------------------------------------------------
    // Lifecycle – start without a name should fail
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithoutNameFails() {
        Matcher m = new Matcher();
        m.setRegex(".*");               // a valid regex
        // No name is set here on purpose
        m.start();

        // The matcher must not be marked as started
        assertFalse("Matcher should not be started when name is missing", m.isStarted());
    }

    // -------------------------------------------------------------------------
    // Lifecycle – start with an invalid regex should fail
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithInvalidRegexFails() {
        Matcher m = new Matcher();
        m.setName("invalidRegex");
        m.setRegex("[unclosed");        // malformed regex -> PatternSyntaxException
        m.start();

        assertFalse("Matcher should not be started when regex is invalid", m.isStarted());
    }

    // -------------------------------------------------------------------------
    // Matching – basic (case‑sensitive) behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testSimpleMatchCaseSensitive() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseSensitive");
        m.setRegex("foo");              // literal "foo"
        m.start();
        assertTrue(m.isStarted());

        // Should match because "foo" appears as a substring
        assertTrue(m.matches("the foo bar"));

        // Should not match when the case differs
        assertFalse(m.matches("the Foo bar"));
    }

    // -------------------------------------------------------------------------
    // Matching – case‑insensitive behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testCaseInsensitiveMatch() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseInsensitive");
        m.setRegex("Bar");
        m.setCaseSensitive(false);     // enable CASE_INSENSITIVE flag
        m.start();

        assertTrue(m.matches("this is a bar"));
        assertTrue(m.matches("this is a BAR"));
        assertTrue(m.matches("this is a BaR"));
    }

    // -------------------------------------------------------------------------
    // Matching – canonical equivalence (composed vs decomposed Unicode)
    // -------------------------------------------------------------------------

    @Test
    public void testCanonEqMatch() throws EvaluationException {
        // The character é can be represented as:
        //   U+00E9 (composed) or  'e' + U+0301 (decomposed)
        String composed = "\u00E9";          // "é"
        String decomposed = "e\u0301";       // "é"

        Matcher m = new Matcher();
        m.setName("canonEq");
        m.setRegex(composed);
        m.setCanonEq(true);                  // enable CANON_EQ flag
        m.start();

        // The pattern compiled with CANON_EQ must treat the two forms as equal
        assertTrue("Decomposed form should match when CANON_EQ is enabled", m.matches(decomposed));
    }

    // -------------------------------------------------------------------------
    // Matching – Unicode case folding
    // -------------------------------------------------------------------------

    @Test
    public void testUnicodeCaseMatch() throws EvaluationException {
        // The Turkish dotted capital I (U+0130) lower‑cases to 'i' only with UNICODE_CASE.
        String capitalIWithDot = "\u0130";   // "İ"
        String lowerI = "i";

        Matcher m = new Matcher();
        m.setName("unicodeCase");
        m.setRegex(capitalIWithDot);
        m.setCaseSensitive(false);          // CASE_INSENSITIVE
        m.setUnicodeCase(true);             // UNICODE_CASE
        m.start();

        assertTrue("Unicode case folding should match lower‑case 'i' with pattern 'İ'",
                m.matches(lowerI));
    }

    // -------------------------------------------------------------------------
    // Lifecycle – stop resets the started flag
    // -------------------------------------------------------------------------

    @Test
    public void testStopResetsStartedFlag() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("stopTest");
        m.setRegex(".*");
        m.start();
        assertTrue(m.isStarted());

        m.stop();
        assertFalse(m.isStarted());

        // After stop, calling matches must throw EvaluationException
        try {
            m.matches("anything");
            fail("Expected EvaluationException after matcher has been stopped");
        } catch (EvaluationException e) {
            assertThat(e.getMessage(), Matchers.containsString("not started"));
        }
    }

    // -------------------------------------------------------------------------
    // matches() before start must throw EvaluationException
    // -------------------------------------------------------------------------

    @Test(expected = EvaluationException.class)
    public void testMatchesBeforeStartThrows() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("notStarted");
        m.setRegex("foo");
        // Deliberately do NOT call start()
        m.matches("foo");
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for flag combinations
    // -------------------------------------------------------------------------

    @Test
    public void testMultipleFlagsCombined() throws EvaluationException {
        // Regex that uses a Unicode character and needs both CASE_INSENSITIVE & UNICODE_CASE
        String pattern = "\u00DF"; // German sharp S (ß)
        String input = "SS";       // Upper‑case representation of ß in case‑folding

        Matcher m = new Matcher();
        m.setName("combinedFlags");
        m.setRegex(pattern);
        m.setCaseSensitive(false);   // CASE_INSENSITIVE
        m.setUnicodeCase(true);      // UNICODE_CASE
        m.start();

        // With both flags, the pattern should match "SS"
        assertTrue(m.matches(input));
    }

    // -------------------------------------------------------------------------
    // Verify that isStarted reflects the internal state correctly after repeated start/stop
    // -------------------------------------------------------------------------

    @Test
    public void testRepeatedStartStop() {
        Matcher m = new Matcher();
        m.setName("repeat");
        m.setRegex("a+");

        // First start
        m.start();
        assertTrue(m.isStarted());

        // Stop
        m.stop();
        assertFalse(m.isStarted());

        // Start again
        m.start();
        assertTrue(m.isStarted());
    }
}

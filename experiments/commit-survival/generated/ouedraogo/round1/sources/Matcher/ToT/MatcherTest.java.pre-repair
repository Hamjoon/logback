package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Matcher}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Simple getter / setter contract for all mutable properties.</li>
 *   <li>Correct handling of the {@code start()} life‑cycle method:
 *       <ul>
 *         <li>normal start with a valid regular expression,</li>
 *         <li>start without a name (error path),</li>
 *         <li>start with an invalid regular expression (PatternSyntaxException).</li>
 *       </ul>
 *   </li>
 *   <li>Behaviour of {@code matches(String)} under different flag configurations
 *       (case‑sensitive, case‑insensitive, Unicode case, canonical equivalence).</li>
 *   <li>Correct exception when {@code matches} is invoked before the matcher is started.</li>
 *   <li>Effect of {@code stop()} on the started state.</li>
 * </ul>
 *
 * <p>Only the public API of {@code Matcher} and its direct super‑classes/interfaces
 * are used – no mocking or subclassing of library types is performed.
 */
public class MatcherTest {

    /* --------------------------------------------------------------
     *  Simple property getters / setters
     * ------------------------------------------------------------*/

    @Test
    public void testRegexGetterSetter() {
        Matcher m = new Matcher();
        assertNull(m.getRegex());

        String regex = "foo.*bar";
        m.setRegex(regex);
        assertEquals(regex, m.getRegex());
    }

    @Test
    public void testNameGetterSetter() {
        Matcher m = new Matcher();
        assertNull(m.getName());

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

        m.setCaseSensitive(true);
        assertTrue(m.isCaseSensitive());
    }

    @Test
    public void testCanonEqFlag() {
        Matcher m = new Matcher();
        assertFalse(m.isCanonEq()); // default false

        m.setCanonEq(true);
        assertTrue(m.isCanonEq());

        m.setCanonEq(false);
        assertFalse(m.isCanonEq());
    }

    @Test
    public void testUnicodeCaseFlag() {
        Matcher m = new Matcher();
        assertFalse(m.isUnicodeCase()); // default false

        m.setUnicodeCase(true);
        assertTrue(m.isUnicodeCase());

        m.setUnicodeCase(false);
        assertFalse(m.isUnicodeCase());
    }

    /* --------------------------------------------------------------
     *  Life‑cycle handling (start / stop / isStarted)
     * ------------------------------------------------------------*/

    @Test
    public void testStartWithoutNameProducesErrorAndDoesNotStart() {
        Matcher m = new Matcher();
        m.setRegex(".*"); // a valid regex
        // name is left null on purpose
        m.start();

        // The matcher must not be marked as started
        assertFalse(m.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexProducesErrorAndDoesNotStart() {
        Matcher m = new Matcher();
        m.setName("invalidRegex");
        m.setRegex("[unclosed"); // malformed regex

        m.start();

        // start should have failed
        assertFalse(m.isStarted());
    }

    @Test
    public void testSuccessfulStartSetsStartedFlag() {
        Matcher m = new Matcher();
        m.setName("valid");
        m.setRegex("a+b*");

        m.start();

        assertTrue(m.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = new Matcher();
        m.setName("valid");
        m.setRegex(".*");
        m.start();
        assertTrue(m.isStarted());

        m.stop();
        assertFalse(m.isStarted());
    }

    /* --------------------------------------------------------------
     *  matches(...) behaviour
     * ------------------------------------------------------------*/

    @Test
    public void testMatchesReturnsTrueWhenPatternFound() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("simple");
        m.setRegex("hello");
        m.start();

        assertTrue(m.matches("say hello world"));
        assertTrue(m.matches("HELLO".toLowerCase()));
    }

    @Test(expected = EvaluationException.class)
    public void testMatchesThrowsWhenNotStarted() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("notStarted");
        m.setRegex("test");
        // deliberately NOT calling start()
        m.matches("any input");
    }

    @Test
    public void testCaseInsensitiveFlagAffectsMatching() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseInsensitive");
        m.setRegex("abc");
        m.setCaseSensitive(false); // enable CASE_INSENSITIVE
        m.setRegex("abc"); // same regex
        m.start();

        // Upper‑case input should match because case sensitivity is disabled
        assertTrue(m.matches("ABC"));
        // Mixed case also matches
        assertTrue(m.matches("AbC"));
    }

    @Test
    public void testCaseSensitiveFlagIsHonoured() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseSensitive");
        m.setRegex("abc");
        m.setCaseSensitive(true); // default, but set explicitly
        m.start();

        assertFalse(m.matches("ABC")); // should NOT match
        assertTrue(m.matches("abc"));
    }

    @Test
    public void testUnicodeCaseFlagAllowsUnicode Case‑Insensitive Matching() throws EvaluationException {
        // The Greek sigma has two lowercase forms: σ and ς.
        // The uppercase form Σ should match both when UNICODE_CASE is enabled.
        Matcher m = new Matcher();
        m.setName("unicodeCase");
        m.setRegex("σ"); // lower‑case sigma
        m.setCaseSensitive(false); // need CASE_INSENSITIVE for Unicode case folding
        m.setUnicodeCase(true);
        m.start();

        // Uppercase sigma should match
        assertTrue(m.matches("Σ"));
        // The other lowercase form should also match
        assertTrue(m.matches("ς"));
    }

    @Test
    public void testCanonEqFlagMatchesCanonicalEquivalents() throws EvaluationException {
        // The character "é" can be represented as a single code point (U+00E9)
        // or as 'e' + COMBINING ACUTE ACCENT (U+0301).
        String single = "\u00E9";               // é
        String decomposed = "e\u0301";           // e + ́

        Matcher m = new Matcher();
        m.setName("canonEq");
        m.setRegex(single);
        m.setCanonEq(true);
        m.start();

        // With CANON_EQ enabled, the pattern should match the decomposed form.
        assertTrue(m.matches(decomposed));
    }

    @Test
    public void testMultipleFlagsCombined() throws EvaluationException {
        // Pattern: letter "a" followed by any number of "b"
        Matcher m = new Matcher();
        m.setName("combinedFlags");
        m.setRegex("a+b+");
        m.setCaseSensitive(false);
        m.setUnicodeCase(true);
        m.setCanonEq(true);
        m.start();

        // Various inputs exercising the combined flags
        assertTrue(m.matches("AABBB"));   // case insensitive
        assertTrue(m.matches("aább"));    // unicode case (á is a case‑variant of Á)
        // Using canonical equivalent of "á" (a + COMBINING ACUTE)
        assertTrue(m.matches("a" + "a\u0301" + "bb"));
    }

    /* --------------------------------------------------------------
     *  Edge cases for null values
     * ------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testStartWithNullRegexThrowsNPE() {
        Matcher m = new Matcher();
        m.setName("nullRegex");
        m.setRegex(null); // explicit null
        // Pattern.compile(null) throws NPE which propagates out of start()
        m.start();
    }

    @Test
    public void testMatchesWithNullInputThrowsNPE() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("nullInput");
        m.setRegex(".*");
        m.start();

        try {
            m.matches(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException npe) {
            // Expected – java.util.regex.Matcher throws NPE when given null input
        }
    }
}

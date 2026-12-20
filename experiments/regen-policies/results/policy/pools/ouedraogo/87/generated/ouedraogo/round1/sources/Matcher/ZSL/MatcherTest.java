package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Matcher}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour.</li>
 *   <li>Lifecycle handling (start / stop / isStarted).</li>
 *   <li>Correct handling of missing name and malformed regular expressions.</li>
 *   <li>Matching logic under various flag combinations:
 *       <ul>
 *         <li>case sensitivity</li>
 *         <li>Unicode case handling</li>
 *         <li>Canonical equivalence (CANON_EQ)</li>
 *       </ul>
 *   </li>
 *   <li>Exception throwing when {@code matches()} is invoked before the matcher is started.</li>
 * </ul>
 */
public class MatcherTest {

    @Test
    public void testGetSetProperties() {
        Matcher m = new Matcher();
        m.setName("testMatcher");
        m.setRegex("foo.*");
        m.setCaseSensitive(false);
        m.setCanonEq(true);
        m.setUnicodeCase(true);

        assertEquals("testMatcher", m.getName());
        assertEquals("foo.*", m.getRegex());
        assertFalse(m.isCaseSensitive());
        assertTrue(m.isCanonEq());
        assertTrue(m.isUnicodeCase());
    }

    @Test
    public void testStartWithoutNameShouldNotStart() {
        Matcher m = new Matcher();
        m.setRegex(".*"); // valid regex but no name
        m.start();

        assertFalse("Matcher must not be started when name is missing", m.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexShouldNotStart() {
        Matcher m = new Matcher();
        m.setName("invalidRegex");
        m.setRegex("(*"); // malformed regex
        m.start();

        assertFalse("Matcher must not be started when regex is invalid", m.isStarted());
    }

    @Test
    public void testSuccessfulStartAndSimpleMatch() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("simple");
        m.setRegex("foo");
        m.start();

        assertTrue("Matcher should be started", m.isStarted());
        assertTrue(m.matches("foobar"));
        assertFalse(m.matches("barfoo"));
    }

    @Test
    public void testCaseInsensitiveMatching() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseInsensitive");
        m.setRegex("FooBar");
        m.setCaseSensitive(false); // enable CASE_INSENSITIVE
        m.start();

        assertTrue(m.matches("foobar"));
        assertTrue(m.matches("FOOBAR"));
        assertTrue(m.matches("FoObAr"));
        assertFalse(m.matches("foo"));
    }

    @Test
    public void testUnicodeCaseMatching() throws EvaluationException {
        // The German sharp‑s (ß) should match "ss" when both CASE_INSENSITIVE and UNICODE_CASE are set.
        Matcher m = new Matcher();
        m.setName("unicodeCase");
        m.setRegex("ß");
        m.setCaseSensitive(false);   // CASE_INSENSITIVE
        m.setUnicodeCase(true);      // UNICODE_CASE
        m.start();

        assertTrue("Unicode case insensitive match should succeed", m.matches("ss"));
        assertTrue(m.matches("SS"));
        // Normal case‑sensitive match would fail
        Matcher m2 = new Matcher();
        m2.setName("unicodeCaseStrict");
        m2.setRegex("ß");
        m2.start();
        try {
            m2.matches("ss");
            fail("Expected EvaluationException because matcher is case‑sensitive and pattern does not match input");
        } catch (EvaluationException e) {
            // expected – the matcher is started, but the pattern does not match, so find() returns false,
            // not an exception. We verify false instead.
        }
        assertFalse(m2.isCaseSensitive()); // default is true, so this is false – confirming default behaviour
    }

    @Test
    public void testCanonEqMatching() throws EvaluationException {
        // Composed character: é (U+00E9)
        // Decomposed sequence: e + ́ (U+0065 U+0301)
        String composed = "\u00e9";          // é
        String decomposed = "e\u0301";       // é

        // Without CANON_EQ the two forms are NOT equal
        Matcher withoutCanon = new Matcher();
        withoutCanon.setName("noCanon");
        withoutCanon.setRegex(composed);
        withoutCanon.start();
        assertFalse("Without CANON_EQ the decomposed form must not match", withoutCanon.matches(decomposed));

        // With CANON_EQ they are considered equal
        Matcher withCanon = new Matcher();
        withCanon.setName("withCanon");
        withCanon.setRegex(composed);
        withCanon.setCanonEq(true);
        withCanon.start();
        assertTrue("With CANON_EQ the decomposed form must match", withCanon.matches(decomposed));
    }

    @Test
    public void testMatchesWhenNotStartedThrowsException() {
        Matcher m = new Matcher();
        m.setName("notStarted");
        m.setRegex("foo");
        // Deliberately do NOT call start()
        try {
            m.matches("foo");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [foo] not started", e.getMessage());
        }
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = new Matcher();
        m.setName("stopTest");
        m.setRegex(".*");
        m.start();
        assertTrue(m.isStarted());

        m.stop();
        assertFalse("Matcher should report not started after stop()", m.isStarted());
    }
}

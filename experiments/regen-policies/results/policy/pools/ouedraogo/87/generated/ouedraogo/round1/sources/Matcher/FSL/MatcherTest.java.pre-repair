package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

public class MatcherTest {

    @Test
    public void testStartRequiresName() {
        Matcher matcher = new Matcher();
        matcher.setRegex(".*");
        // deliberately do NOT set name
        matcher.start();
        assertFalse("Matcher should not be started when name is missing", matcher.isStarted());
    }

    @Test
    public void testStartWithInvalidRegex() {
        Matcher matcher = new Matcher();
        matcher.setName("invalidRegex");
        matcher.setRegex("["); // malformed regex
        matcher.start();
        assertFalse("Matcher should not be started when regex is invalid", matcher.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher matcher = new Matcher();
        matcher.setName("simple");
        matcher.setRegex("foo");
        matcher.start();
        assertTrue("Matcher should be started after successful start()", matcher.isStarted());

        matcher.stop();
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());
    }

    @Test
    public void testMatchesWhenStarted() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("contains");
        matcher.setRegex("bar");
        matcher.start();
        assertTrue("Should find substring 'bar' inside the input", matcher.matches("foobarbaz"));
        assertFalse("Should not match when substring is absent", matcher.matches("foobaz"));
    }

    @Test
    public void testMatchesNotStartedThrows() {
        Matcher matcher = new Matcher();
        matcher.setName("notStarted");
        matcher.setRegex("test");
        // Do NOT call start()
        try {
            matcher.matches("test");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [test] not started", e.getMessage());
        }
    }

    @Test
    public void testCaseInsensitiveMatching() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("caseInsensitive");
        matcher.setRegex("FooBar");
        matcher.setCaseSensitive(false); // enable CASE_INSENSITIVE flag
        matcher.start();

        assertTrue("Case‑insensitive match should succeed (lower case input)", matcher.matches("foobar"));
        assertTrue("Case‑insensitive match should succeed (mixed case input)", matcher.matches("FoObAr"));
        // When caseSensitive stays true the match should fail
        Matcher caseSensitiveMatcher = new Matcher();
        caseSensitiveMatcher.setName("caseSensitive");
        caseSensitiveMatcher.setRegex("FooBar");
        caseSensitiveMatcher.setCaseSensitive(true);
        caseSensitiveMatcher.start();
        assertFalse("Case‑sensitive match should fail for different case", caseSensitiveMatcher.matches("foobar"));
    }

    @Test
    public void testCanonEqMatching() throws EvaluationException {
        // Unicode code point for 'é' (U+00E9) and its canonical decomposition 'e' + combining acute accent (U+0301)
        String composedEAcute = "\u00E9";      // é
        String decomposedEAcute = "e\u0301";   // e + ́

        // Without canonical equivalence the strings are not considered equal
        Matcher withoutCanonEq = new Matcher();
        withoutCanonEq.setName("withoutCanonEq");
        withoutCanonEq.setRegex(composedEAcute);
        withoutCanonEq.setCanonEq(false);
        withoutCanonEq.start();
        assertFalse("Without CANON_EQ the decomposed form should not match", withoutCanonEq.matches(decomposedEAcute));

        // With canonical equivalence the strings should match
        Matcher withCanonEq = new Matcher();
        withCanonEq.setName("withCanonEq");
        withCanonEq.setRegex(composedEAcute);
        withCanonEq.setCanonEq(true);
        withCanonEq.start();
        assertTrue("With CANON_EQ the decomposed form should match", withCanonEq.matches(decomposedEAcute));
    }

    @Test
    public void testUnicodeCaseFlagDoesNotBreakMatching() throws EvaluationException {
        // The German sharp s (ß) upper‑cases to "SS" only when UNICODE_CASE is enabled together with CASE_INSENSITIVE.
        // For the purpose of this test we verify that enabling the flag does not prevent a normal case‑insensitive match.
        Matcher matcher = new Matcher();
        matcher.setName("unicodeCase");
        matcher.setRegex("straße");
        matcher.setCaseSensitive(false);      // enable CASE_INSENSITIVE
        matcher.setUnicodeCase(true);         // enable UNICODE_CASE
        matcher.start();

        assertTrue("Unicode case flag should allow case‑insensitive match for ASCII characters", matcher.matches("STRASSE"));
    }

    @Test
    public void testGettersAndSetters() {
        Matcher matcher = new Matcher();

        matcher.setName("myMatcher");
        assertEquals("myMatcher", matcher.getName());

        matcher.setRegex("^abc$");
        assertEquals("^abc$", matcher.getRegex());

        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive());

        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq());

        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase());
    }
}

package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

public class MatcherTest {

    /* --------------------------------------------------------------
     *  Basic getter / setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetRegex() {
        Matcher m = new Matcher();
        String regex = "foo.*bar";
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
        m.setCaseSensitive(false);
        assertFalse(m.isCaseSensitive());
        m.setCaseSensitive(true);
        assertTrue(m.isCaseSensitive());
    }

    @Test
    public void testCanonEqFlag() {
        Matcher m = new Matcher();
        m.setCanonEq(true);
        assertTrue(m.isCanonEq());
        m.setCanonEq(false);
        assertFalse(m.isCanonEq());
    }

    @Test
    public void testUnicodeCaseFlag() {
        Matcher m = new Matcher();
        m.setUnicodeCase(true);
        assertTrue(m.isUnicodeCase());
        m.setUnicodeCase(false);
        assertFalse(m.isUnicodeCase());
    }

    /* --------------------------------------------------------------
     *  Lifecycle tests (start / stop / isStarted)
     * -------------------------------------------------------------- */

    @Test
    public void testStartWhenProperlyConfigured() {
        Matcher m = new Matcher();
        m.setName("valid");
        m.setRegex("abc");
        m.start();
        assertTrue("Matcher should be started", m.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = new Matcher();
        m.setName("valid");
        m.setRegex("abc");
        m.start();
        assertTrue(m.isStarted());
        m.stop();
        assertFalse(m.isStarted());
    }

    /* --------------------------------------------------------------
     *  matches() happy‑path tests
     * -------------------------------------------------------------- */

    @Test
    public void testMatchesPositive() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("test");
        m.setRegex("hello");
        m.start();
        assertTrue(m.matches("well, hello world"));
    }

    @Test
    public void testMatchesNegative() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("test");
        m.setRegex("goodbye");
        m.start();
        assertFalse(m.matches("hello there"));
    }

    /* --------------------------------------------------------------
     *  matches() when matcher is not started
     * -------------------------------------------------------------- */

    @Test(expected = EvaluationException.class)
    public void testMatchesWhenNotStartedThrows() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("noStart");
        m.setRegex("something");
        // deliberately NOT calling start()
        m.matches("anything");
    }

    /* --------------------------------------------------------------
     *  Edge‑case tests
     * -------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenNameIsMissing() {
        Matcher m = new Matcher();
        m.setRegex("abc");
        // name is NOT set
        m.start();
        assertFalse("Matcher should not start without a name", m.isStarted());
    }

    @Test
    public void testStartFailsWithInvalidRegex() {
        Matcher m = new Matcher();
        m.setName("badRegex");
        m.setRegex("*["); // malformed regex
        m.start();
        assertFalse("Matcher should not start with an invalid regex", m.isStarted());
    }

    @Test(expected = NullPointerException.class)
    public void testStartThrowsWhenRegexIsNull() {
        Matcher m = new Matcher();
        m.setName("nullRegex");
        m.setRegex(null); // will cause NPE inside Pattern.compile
        m.start();        // NPE propagates
    }

    @Test
    public void testCaseInsensitiveMatching() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("ci");
        m.setRegex("AbC");
        m.setCaseSensitive(false); // enable CASE_INSENSITIVE
        m.start();
        assertTrue("Case‑insensitive match should succeed", m.matches("aBc"));
        assertTrue(m.matches("ABC"));
        assertTrue(m.matches("abc"));
    }

    @Test
    public void testCanonicalEquivalence() throws EvaluationException {
        // composed é (U+00E9) vs decomposed e + ́ (U+0301)
        String composed = "\u00E9";   // é
        String decomposed = "e\u0301"; // e + combining acute

        Matcher m = new Matcher();
        m.setName("canon");
        m.setRegex(composed);
        m.setCanonEq(true);
        m.start();
        assertTrue("Canonical equivalence should match decomposed form", m.matches(decomposed));
    }

    @Test
    public void testCanonicalEquivalenceDisabled() throws EvaluationException {
        String composed = "\u00E9";
        String decomposed = "e\u0301";

        Matcher m = new Matcher();
        m.setName("canonOff");
        m.setRegex(composed);
        // canonEq left false (default)
        m.start();
        assertFalse("Without CANON_EQ the decomposed form must NOT match", m.matches(decomposed));
    }

    @Test
    public void testUnicodeCaseMatching() throws EvaluationException {
        // Turkish dotted and dot‑less i
        // regex uses capital I (U+0049)
        // input uses small dotless i (U+0131)
        Matcher m = new Matcher();
        m.setName("unicodeCase");
        m.setRegex("I");
        m.setCaseSensitive(false);   // need CASE_INSENSITIVE
        m.setUnicodeCase(true);       // enable Unicode case folding
        m.start();

        assertTrue("Unicode case folding should match Turkish dotless i", m.matches("\u0131"));
    }

    @Test
    public void testStopPreventsFurtherMatching() {
        Matcher m = new Matcher();
        m.setName("stopTest");
        m.setRegex("foo");
        m.start();
        assertTrue(m.isStarted());

        m.stop();
        assertFalse(m.isStarted());

        try {
            m.matches("foo");
            fail("Expected EvaluationException after matcher was stopped");
        } catch (EvaluationException e) {
            // expected
        }
    }
}

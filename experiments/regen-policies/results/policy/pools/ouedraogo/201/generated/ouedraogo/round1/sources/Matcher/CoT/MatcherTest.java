package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

public class MatcherTest {

    /* -------------------------------------------------
     *  1.  Public methods extracted from Matcher class
     * -------------------------------------------------
     *
     * public String getRegex()
     * public void setRegex(String regex)
     * public void start()
     * public void stop()
     * public boolean isStarted()
     * public boolean matches(String input) throws EvaluationException
     * public boolean isCanonEq()
     * public void setCanonEq(boolean canonEq)
     * public boolean isCaseSensitive()
     * public void setCaseSensitive(boolean caseSensitive)
     * public boolean isUnicodeCase()
     * public void setUnicodeCase(boolean unicodeCase)
     * public String getName()
     * public void setName(String name)
     *
     */

    /* -------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testStartAndIsStarted_WithValidNameAndRegex() {
        Matcher m = new Matcher();
        m.setName("testMatcher");
        m.setRegex("foo");
        m.start();
        assertTrue("Matcher should be started after successful start()", m.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = new Matcher();
        m.setName("testMatcher");
        m.setRegex("foo");
        m.start();
        assertTrue(m.isStarted());
        m.stop();
        assertFalse("Matcher should not be started after stop()", m.isStarted());
    }

    @Test
    public void testMatchesWhenStarted() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("simple");
        m.setRegex("bar");
        m.start();
        assertTrue(m.matches("foobar"));
        assertFalse(m.matches("baz"));
    }

    @Test(expected = EvaluationException.class)
    public void testMatchesWhenNotStartedThrowsException() throws EvaluationException {
        Matcher m = new Matcher();
        m.setRegex(".*");
        // deliberately do NOT set name -> start() will not be called
        // calling matches should throw EvaluationException
        m.matches("anything");
    }

    @Test
    public void testGetSetNameAndRegex() {
        Matcher m = new Matcher();
        m.setName("myMatcher");
        m.setRegex("abc");
        assertEquals("myMatcher", m.getName());
        assertEquals("abc", m.getRegex());
    }

    @Test
    public void testCaseSensitiveFlag() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseSensitive");
        m.setRegex("Hello");
        m.setCaseSensitive(true);
        m.start();
        assertTrue(m.matches("Hello world"));
        assertFalse(m.matches("hello world"));
    }

    @Test
    public void testCaseInsensitiveFlag() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseInsensitive");
        m.setRegex("Hello");
        m.setCaseSensitive(false); // make it case‑insensitive
        m.start();
        assertTrue(m.matches("hello world"));
        assertTrue(m.matches("HeLLo there"));
    }

    @Test
    public void testUnicodeCaseFlag() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("unicodeCase");
        // The German sharp s (ß) upper‑cases to "SS" when UNICODE_CASE is enabled
        m.setRegex("ß");
        m.setCaseSensitive(false);
        m.setUnicodeCase(true);
        m.start();
        // input contains the uppercase representation "SS"
        assertTrue(m.matches("SS"));
    }

    @Test
    public void testCanonEqFlag() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("canonEq");
        // regex uses composed é (U+00E9)
        m.setRegex("\u00E9");
        m.setCanonEq(true);
        m.start();
        // input uses decomposed e + combining acute accent (U+0301)
        assertTrue(m.matches("e\u0301"));
    }

    @Test
    public void testEmptyRegexMatchesAnything() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("emptyRegex");
        m.setRegex("");
        m.start();
        assertTrue(m.matches("anything"));
        assertTrue(m.matches(""));
    }

    /* -------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testStartFailsWhenNameIsNull() {
        Matcher m = new Matcher();
        // name is not set -> start should log an error and NOT set started flag
        m.setRegex(".*");
        m.start();
        assertFalse("Matcher must not be started when name is null", m.isStarted());
    }

    @Test
    public void testStartFailsWithInvalidRegex() {
        Matcher m = new Matcher();
        m.setName("badRegex");
        m.setRegex("[unclosedBracket");
        m.start();
        // PatternSyntaxException is caught inside start(), so matcher stays not started
        assertFalse("Matcher must not be started when regex is invalid", m.isStarted());
    }

    @Test(expected = NullPointerException.class)
    public void testStartThrowsNPEWhenRegexIsNull() {
        Matcher m = new Matcher();
        m.setName("nullRegex");
        m.setRegex(null); // Pattern.compile(null) throws NPE which is NOT caught
        m.start(); // NPE propagates
    }

    @Test
    public void testMultipleFlagsCombined() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("combined");
        // regex that matches the Greek small letter sigma (σ) but not final sigma (ς)
        m.setRegex("\u03C3");
        m.setCaseSensitive(false);
        m.setCanonEq(true);
        m.setUnicodeCase(true);
        m.start();
        // input contains the final sigma (should NOT match) – verify that flags do not cause false positives
        assertFalse(m.matches("\u03C2"));
        // input contains the normal sigma – should match
        assertTrue(m.matches("\u03C3"));
    }

    @Test
    public void testStopDoesNotAffectUnstartedMatcher() {
        Matcher m = new Matcher();
        // never started
        m.stop();
        assertFalse(m.isStarted());
    }

    @Test
    public void testSetAndGetFlagsIndividually() {
        Matcher m = new Matcher();
        m.setCaseSensitive(false);
        m.setCanonEq(true);
        m.setUnicodeCase(true);
        assertFalse(m.isCaseSensitive());
        assertTrue(m.isCanonEq());
        assertTrue(m.isUnicodeCase());
    }

}

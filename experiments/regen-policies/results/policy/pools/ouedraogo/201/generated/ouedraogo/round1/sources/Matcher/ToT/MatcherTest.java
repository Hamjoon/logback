package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MatcherTest {

    /* --------------------------------------------------------------------- *
     *  Basic getters / setters
     * --------------------------------------------------------------------- */
    @Test
    public void testGetSetNameAndRegex() {
        Matcher m = new Matcher();
        m.setName("myMatcher");
        m.setRegex("foo.*");
        assertEquals("myMatcher", m.getName());
        assertEquals("foo.*", m.getRegex());
    }

    @Test
    public void testGetSetFlags() {
        Matcher m = new Matcher();
        // defaults
        assertTrue(m.isCaseSensitive());
        assertFalse(m.isCanonEq());
        assertFalse(m.isUnicodeCase());

        // change them
        m.setCaseSensitive(false);
        m.setCanonEq(true);
        m.setUnicodeCase(true);

        assertFalse(m.isCaseSensitive());
        assertTrue(m.isCanonEq());
        assertTrue(m.isUnicodeCase());
    }

    /* --------------------------------------------------------------------- *
     *  start() / isStarted() behaviour
     * --------------------------------------------------------------------- */
    @Test
    public void testStartWithoutNameDoesNotStart() {
        Matcher m = new Matcher();
        m.setRegex(".*");
        // name is left null on purpose
        m.start();
        assertFalse("Matcher should not be started when name is missing", m.isStarted());
    }

    @Test
    public void testStartWithValidRegexStartsSuccessfully() {
        Matcher m = new Matcher();
        m.setName("valid");
        m.setRegex("hello");
        m.start();
        assertTrue("Matcher should be started with valid name and regex", m.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexDoesNotStart() {
        Matcher m = new Matcher();
        m.setName("bad");
        m.setRegex("[unclosed");
        m.start();
        assertFalse("Matcher should not be started when regex is syntactically invalid", m.isStarted());
    }

    @Test(expected = NullPointerException.class)
    public void testStartWithNullRegexThrowsNPE() {
        Matcher m = new Matcher();
        m.setName("nullRegex");
        m.setRegex(null);
        // Pattern.compile(null) throws NPE which propagates out of start()
        m.start();
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher m = new Matcher();
        m.setName("toStop");
        m.setRegex(".*");
        m.start();
        assertTrue(m.isStarted());
        m.stop();
        assertFalse("Matcher should not be started after stop()", m.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  matches() happy path
     * --------------------------------------------------------------------- */
    @Test
    public void testMatchesSimplePattern() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("simple");
        m.setRegex("foo");
        m.start();
        assertTrue(m.matches("this foo bar"));
        assertFalse(m.matches("no match here"));
    }

    @Test
    public void testMatchesCaseInsensitiveWhenFlagDisabled() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseInsensitive");
        m.setRegex("abc");
        m.setCaseSensitive(false); // make it case‑insensitive
        m.start();
        assertTrue(m.matches("XYZ abc 123"));
        assertTrue(m.matches("XYZ ABC 123"));
    }

    @Test
    public void testMatchesCanonEq() throws EvaluationException {
        // "e\u0301" (e + COMBINING ACUTE ACCENT) is canonically equivalent to "\u00E9"
        Matcher m = new Matcher();
        m.setName("canonEq");
        m.setRegex("\u00E9"); // é as a single code point
        m.setCanonEq(true);
        m.start();
        assertTrue("Canonical equivalence should allow match", m.matches("e\u0301"));
    }

    @Test
    public void testMatchesUnicodeCase() throws EvaluationException {
        // Greek sigma has two lowercase forms: \u03C2 (final sigma) and \u03C3 (sigma)
        // Uppercase sigma is \u03A3. With UNICODE_CASE flag both lowercase forms should match.
        Matcher m = new Matcher();
        m.setName("unicodeCase");
        m.setRegex("\u03A3"); // uppercase sigma
        m.setCaseSensitive(false); // need case‑insensitive for UNICODE_CASE to matter
        m.setUnicodeCase(true);
        m.start();
        assertTrue(m.matches("\u03C2")); // final sigma
        assertTrue(m.matches("\u03C3")); // normal sigma
    }

    @Test
    public void testMatchesEmptyRegexMatchesAnything() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("empty");
        m.setRegex("");
        m.start();
        assertTrue(m.matches("anything"));
        assertTrue(m.matches(""));
    }

    /* --------------------------------------------------------------------- *
     *  matches() error scenarios
     * --------------------------------------------------------------------- */
    @Test
    public void testMatchesWhenNotStartedThrowsEvaluationException() {
        Matcher m = new Matcher();
        m.setName("notStarted");
        m.setRegex("foo");
        // deliberately do NOT call start()
        try {
            m.matches("foo");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [foo] not started", e.getMessage());
        }
    }

    @Test
    public void testMatchesAfterStopThrowsEvaluationException() {
        Matcher m = new Matcher();
        m.setName("stopped");
        m.setRegex("bar");
        m.start();
        assertTrue(m.isStarted());
        m.stop();
        assertFalse(m.isStarted());
        try {
            m.matches("bar");
            fail("Expected EvaluationException after matcher has been stopped");
        } catch (EvaluationException e) {
            assertEquals("Matcher [bar] not started", e.getMessage());
        }
    }
}

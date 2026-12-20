package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MatcherTest {

    /**
     * Verify that a Matcher that has not been given a name cannot be started.
     * The start() method should log an error and leave the component in the
     * stopped state.
     */
    @Test
    public void startFailsWhenNameIsNull() {
        Matcher m = new Matcher();          // no name set
        m.setRegex(".*");                    // any valid regex
        m.start();                           // should not start
        assertFalse("Matcher should not be started when name is null", m.isStarted());
    }

    /**
     * Verify that an invalid regular expression prevents the matcher from
     * starting but does not throw an exception to the caller (the error is
     * logged internally).
     */
    @Test
    public void startFailsWhenRegexIsInvalid() {
        Matcher m = new Matcher();
        m.setName("invalidRegex");
        m.setRegex("[unclosed");             // illegal regex
        m.start();                           // compilation fails internally
        assertFalse("Matcher should not be started with an invalid regex", m.isStarted());
    }

    /**
     * Basic happy‑path test: a correctly configured matcher should start,
     * find a substring (because Matcher.find() is used) and report matches
     * correctly.
     */
    @Test
    public void matchesFindsSubstringWhenStarted() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("simple");
        m.setRegex("foo");
        m.start();
        assertTrue("Matcher should be started", m.isStarted());

        // The regex "foo" appears inside the input string – find() should succeed.
        assertTrue(m.matches("abcfooXYZ"));

        // A string that does not contain the pattern must return false.
        assertFalse(m.matches("barbaz"));
    }

    /**
     * When the matcher has not been started, calling {@code matches}
     * must throw an {@link EvaluationException}.
     */
    @Test
    public void matchesThrowsWhenNotStarted() {
        Matcher m = new Matcher();
        m.setName("notStarted");
        m.setRegex(".*"); // any regex, we will not call start()
        try {
            m.matches("anything");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [.*] not started", e.getMessage());
        }
    }

    /**
     * Verify that the {@code caseSensitive} flag influences matching.
     * With case‑insensitivity enabled the pattern should match irrespective of
     * the case of the input.
     */
    @Test
    public void caseInsensitiveMatching() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseInsensitive");
        m.setRegex("abc");
        m.setCaseSensitive(false);          // enable CASE_INSENSITIVE flag
        m.start();

        assertTrue("Case‑insensitive matcher should match upper‑case input", m.matches("ABC"));
        assertTrue("Case‑insensitive matcher should also match lower‑case input", m.matches("abc"));
    }

    /**
     * Verify that the default case‑sensitive behaviour works as documented.
     */
    @Test
    public void caseSensitiveDefault() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("caseSensitive");
        m.setRegex("abc");                  // lower‑case pattern
        // caseSensitive defaults to true; do not change it
        m.start();

        assertFalse("Default case‑sensitive matcher must not match different case", m.matches("ABC"));
        assertTrue("Matcher must match exact case", m.matches("abc"));
    }

    /**
     * The {@code stop()} method must reset the started flag.
     */
    @Test
    public void stopResetsStartedFlag() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("toBeStopped");
        m.setRegex(".*");
        m.start();
        assertTrue("Matcher should be started before stop()", m.isStarted());

        m.stop();
        assertFalse("Matcher should not be started after stop()", m.isStarted());

        // After stopping, matches() must again throw EvaluationException.
        try {
            m.matches("any");
            fail("Expected EvaluationException after matcher has been stopped");
        } catch (EvaluationException e) {
            // expected
        }
    }

    /**
     * Setting the {@code canonEq} and {@code unicodeCase} flags must not
     * prevent the matcher from starting.  The behaviour of these flags is
     * delegated to the underlying {@link java.util.regex.Pattern}, so we
     * simply verify that a matcher with those flags can start and match.
     */
    @Test
    public void flagsDoNotPreventStart() throws EvaluationException {
        Matcher m = new Matcher();
        m.setName("flagsTest");
        m.setRegex("\\u00E9");              // Unicode character é
        m.setCanonEq(true);
        m.setUnicodeCase(true);
        m.start();

        assertTrue("Matcher should be started when canonEq and unicodeCase are set", m.isStarted());

        // The pattern should match the same character in its canonical form.
        assertTrue(m.matches("\u00E9"));    // direct match
        // Also matches the composed form (e + acute) when canonical equivalence is on.
        assertTrue(m.matches("\u0065\u0301"));
    }
}

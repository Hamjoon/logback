package ch.qos.logback.core.boolex;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Matcher#matches(String)}.
 */
public class Matcher_matches_6_SBDTest {

    @Test
    public void testMatches() throws Exception {
        // 1. Normal operation – matcher started, pattern matches
        Matcher matcher = new Matcher();
        // provide a context – required for the component to start correctly
        matcher.setContext(new ContextBase());
        matcher.setRegex("foo");          // simple literal regex
        matcher.start();                  // initialise internal Pattern etc.

        assertTrue("Pattern should match when substring is present", matcher.matches("foobar"));
        assertFalse("Pattern should not match when substring is absent", matcher.matches("barbaz"));

        // 2. Normal operation – matcher started, pattern does NOT match
        matcher.setRegex("^abc$");        // anchored regex
        // need to restart to re‑compile the pattern
        matcher.stop();
        matcher.start();

        assertTrue("Exact match should succeed", matcher.matches("abc"));
        assertFalse("Exact match should fail for different input", matcher.matches("abcd"));

        // 3. Error case – matcher not started should throw EvaluationException
        Matcher notStarted = new Matcher();
        notStarted.setRegex(".*");        // any regex, but we deliberately do NOT call start()
        try {
            notStarted.matches("anything");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // expected – verify the message contains the regex we supplied
            assertThat(e.getMessage(), Matchers.containsString("Matcher [.*] not started"));
        }
    }
}

package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class Matcher_matches_6_SBDTest {

    @Test
    public void testMatches() {
        // Create a Matcher and configure it with a simple regex
        Matcher matcher = new Matcher();
        matcher.setRegex("foo.*");

        // The Matcher needs a Context before it can be started.
        Context context = new ContextBase();
        matcher.setContext(context);

        // Before the matcher is started, calling matches should throw EvaluationException
        try {
            matcher.matches("foobar");
            fail("Expected EvaluationException because matcher has not been started");
        } catch (EvaluationException e) {
            // expected – the matcher is not started yet
            assertEquals("Matcher [foo.*] not started", e.getMessage());
        }

        // Start the matcher – this compiles the pattern and sets the started flag
        matcher.start();

        // Positive case: input matches the regex
        try {
            assertTrue("Input 'foobar' should match the pattern", matcher.matches("foobar"));
        } catch (EvaluationException e) {
            fail("Did not expect EvaluationException after matcher was started: " + e.getMessage());
        }

        // Negative case: input does not match the regex
        try {
            assertFalse("Input 'barfoo' should not match the pattern", matcher.matches("barfoo"));
        } catch (EvaluationException e) {
            fail("Did not expect EvaluationException after matcher was started: " + e.getMessage());
        }
    }
}

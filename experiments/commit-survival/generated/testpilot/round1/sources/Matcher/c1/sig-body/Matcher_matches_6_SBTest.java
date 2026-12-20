package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_matches_6_SBTest {

    @Test
    public void testMatches() throws Exception {
        Matcher matcher = new Matcher();

        // configure the matcher but do NOT start it yet
        matcher.setRegex("foo.*");

        // 1. Verify that calling matches() before the matcher is started throws EvaluationException
        try {
            matcher.matches("foobar");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [foo.*] not started", e.getMessage());
        }

        // 2. Start the matcher and verify correct matching behaviour
        matcher.start();

        // a) Input that satisfies the regex should return true
        assertTrue("Expected match for input 'foobar'", matcher.matches("foobar"));

        // b) Input that does NOT satisfy the regex should return false
        assertFalse("Expected no match for input 'barfoo'", matcher.matches("barfoo"));

        // 3. Stop the matcher and ensure it again throws EvaluationException
        matcher.stop();
        try {
            matcher.matches("foobar");
            fail("Expected EvaluationException because matcher was stopped");
        } catch (EvaluationException e) {
            // expected – no further assertions needed
        }
    }
}

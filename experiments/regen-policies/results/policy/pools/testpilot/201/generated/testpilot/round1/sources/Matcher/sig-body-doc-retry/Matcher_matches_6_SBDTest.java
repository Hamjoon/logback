package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_matches_6_SBDTest {

    @Test
    public void testMatches() throws EvaluationException {
        // ----- Normal operation (started matcher) -----
        Matcher startedMatcher = new Matcher();
        startedMatcher.setRegex("foo.*");   // simple regex
        startedMatcher.start();             // initialise the matcher

        // positive case – input contains a substring that satisfies the regex
        assertTrue("Expected match for input \"foobar\"", startedMatcher.matches("foobar"));
        // another positive case – regex can be found later in the string
        assertTrue("Expected match for input \"barfoo\"", startedMatcher.matches("barfoo"));
        // negative case – no part of the input matches the regex
        assertFalse("Did not expect a match for input \"baz\"", startedMatcher.matches("baz"));

        // ----- Error case (matcher not started) -----
        Matcher notStartedMatcher = new Matcher();
        notStartedMatcher.setRegex("foo.*"); // regex is set but start() is NOT called

        try {
            notStartedMatcher.matches("foobar");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // expected exception – verify the message contains the regex for clarity
            assertTrue(e.getMessage().contains("foo.*"));
        }
    }
}

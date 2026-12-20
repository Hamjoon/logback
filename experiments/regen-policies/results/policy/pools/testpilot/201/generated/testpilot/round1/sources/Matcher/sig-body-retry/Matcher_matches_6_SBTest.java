package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_matches_6_SBTest {

    @Test
    public void testMatches() throws EvaluationException {
        // 1. Verify that calling matches() before the matcher is started throws EvaluationException
        Matcher matcher = new Matcher();
        matcher.setRegex("foo"); // simple literal pattern
        try {
            matcher.matches("foobar");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // expected – message should contain the regex name
            assertTrue(e.getMessage().contains("foo"));
        }

        // 2. Start the matcher and verify correct matching behaviour
        matcher.start();
        // a) Positive case – pattern is found
        assertTrue("Pattern 'foo' should be found in 'foobar'", matcher.matches("foobar"));
        // b) Negative case – pattern is not found
        assertFalse("Pattern 'foo' should not be found in 'barbaz'", matcher.matches("barbaz"));

        // 3. Use a more complex regex to ensure the underlying java.util.regex.Matcher.find() logic is exercised
        Matcher complexMatcher = new Matcher();
        complexMatcher.setRegex("a.*b"); // matches any substring that starts with 'a' and ends with 'b'
        complexMatcher.start();

        // a) Should match because a substring "aXYZb" exists
        assertTrue("Should match substring aXYZb", complexMatcher.matches("xxaXYZbzz"));
        // b) Should not match because there is no 'a' followed later by 'b'
        assertFalse("Should not match when no suitable substring exists", complexMatcher.matches("abacus"));
    }
}

package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_matches_6_SDTest {

    @Test
    public void testMatches() throws EvaluationException {
        // Arrange – create a Matcher that accepts strings starting with "foo"
        Matcher matcher = new Matcher();
        matcher.setRegex("^foo.*$");   // regular expression
        matcher.start();               // compile the pattern

        // Act & Assert – positive case
        assertTrue("String \"foobar\" should match the pattern", matcher.matches("foobar"));

        // Act & Assert – negative case
        assertFalse("String \"barfoo\" should NOT match the pattern", matcher.matches("barfoo"));

        // Additional sanity check – empty string does not match
        assertFalse("Empty string should NOT match the pattern", matcher.matches(""));
    }
}

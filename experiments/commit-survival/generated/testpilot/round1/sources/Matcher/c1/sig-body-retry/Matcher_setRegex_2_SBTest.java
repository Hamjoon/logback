package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setRegex_2_SBTest {

    @Test
    public void testSetRegex() throws EvaluationException {
        // Create a Matcher instance and configure it with a simple regular expression.
        Matcher matcher = new Matcher();
        matcher.setRegex("foo.*");

        // Initialise the matcher so that the pattern is compiled.
        matcher.start();

        // The pattern should match strings that start with "foo".
        assertTrue("Pattern should match \"foobar\"", matcher.matches("foobar"));
        assertTrue("Pattern should match \"foo\"", matcher.matches("foo"));

        // It should not match strings that do not satisfy the pattern.
        assertFalse("Pattern should not match \"bar\"", matcher.matches("bar"));
        assertFalse("Pattern should not match empty string", matcher.matches(""));
    }
}

package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setRegex_2_STest {

    @Test
    public void testSetRegex() throws EvaluationException {
        // Create a Matcher instance
        Matcher matcher = new Matcher();

        // First regex
        String firstRegex = "^test\\d+$";
        matcher.setRegex(firstRegex);
        // Verify that the regex was stored correctly
        assertEquals("Regex should be stored after setRegex", firstRegex, matcher.getRegex());

        // Start the matcher so the pattern is compiled
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Verify matching behaviour with the first regex
        assertTrue("String \"test123\" should match the first regex", matcher.matches("test123"));
        assertFalse("String \"foo\" should not match the first regex", matcher.matches("foo"));

        // Change the regex and re‑start the matcher
        matcher.stop();
        String secondRegex = "^foo.*";
        matcher.setRegex(secondRegex);
        assertEquals("Regex should be updated after second setRegex", secondRegex, matcher.getRegex());

        matcher.start();
        assertTrue("Matcher should be started again after restart", matcher.isStarted());

        // Verify matching behaviour with the second regex
        assertTrue("String \"foobar\" should match the second regex", matcher.matches("foobar"));
        assertFalse("String \"test123\" should not match the second regex", matcher.matches("test123"));
    }
}

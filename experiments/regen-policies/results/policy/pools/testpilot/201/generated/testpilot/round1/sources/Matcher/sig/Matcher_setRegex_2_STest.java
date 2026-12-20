package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setRegex_2_STest {

    @Test
    public void testSetRegex() {
        // Create a concrete instance of Matcher (it's not abstract in the current Logback version)
        Matcher matcher = new Matcher() {};

        // Set a valid regular expression
        String regex = "^hello.*$";
        matcher.setRegex(regex);

        // Verify that the regex was stored correctly
        assertEquals("The regex should be stored unchanged", regex, matcher.getRegex());

        // Start the matcher (required before evaluation)
        matcher.start();
        assertTrue("Matcher should be started after calling start()", matcher.isStarted());

        // Evaluate a string that matches the pattern
        assertTrue("String 'hello world' should match the regex", matcher.evaluate("hello world"));

        // Evaluate a string that does NOT match the pattern
        assertFalse("String 'goodbye' should not match the regex", matcher.evaluate("goodbye"));
    }
}

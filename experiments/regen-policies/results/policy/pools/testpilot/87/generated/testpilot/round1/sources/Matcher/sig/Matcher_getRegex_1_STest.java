package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_STest {

    @Test
    public void testGetRegex() {
        // Create a concrete Matcher instance via an anonymous subclass
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Simple stub implementation; not relevant for this test
                return false;
            }
        };

        // Initially, the regex should be null
        assertNull("Regex should be null before being set", matcher.getRegex());

        // Define a test regex and set it
        String testRegex = "^INFO.*$";
        matcher.setRegex(testRegex);

        // Verify that getRegex returns the exact string that was set
        assertEquals("getRegex should return the regex that was set", testRegex, matcher.getRegex());

        // Change the regex to another value and verify again
        String anotherRegex = "WARN|ERROR";
        matcher.setRegex(anotherRegex);
        assertEquals("getRegex should reflect the most recent regex value", anotherRegex, matcher.getRegex());
    }
}

package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_SBTest {

    @Test
    public void testGetRegex() {
        // Create a concrete instance of Matcher via an anonymous subclass
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Simple stub implementation; not relevant for getRegex()
                return false;
            }
        };

        // Define a regex pattern and assign it to the matcher
        String expectedRegex = "^test.*$";
        matcher.setRegex(expectedRegex);

        // Verify that getRegex returns the value that was set
        assertEquals("getRegex should return the regex that was set", expectedRegex, matcher.getRegex());

        // Start the matcher to ensure the internal state does not affect getRegex()
        matcher.start();

        // After start, getRegex should still return the same value
        assertEquals("getRegex should still return the original regex after start()", expectedRegex, matcher.getRegex());
    }
}

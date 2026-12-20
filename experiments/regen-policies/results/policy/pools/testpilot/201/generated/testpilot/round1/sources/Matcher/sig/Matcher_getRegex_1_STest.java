package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_STest {

    @Test
    public void testGetRegex() {
        // Create a concrete instance of the abstract Matcher class
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // simple stub implementation – not relevant for this test
                return false;
            }
        };

        // 1. Before any configuration the regex should be null
        assertNull("Initial regex should be null", matcher.getRegex());

        // 2. Set a regex and verify that getRegex returns the same value
        String expectedRegex = "foo.*";
        matcher.setRegex(expectedRegex);
        assertEquals("Regex after setRegex should be returned unchanged", expectedRegex, matcher.getRegex());

        // 3. Start the matcher (which compiles the pattern) and ensure the regex is still the same
        matcher.start();
        assertEquals("Regex after start should remain unchanged", expectedRegex, matcher.getRegex());
    }
}

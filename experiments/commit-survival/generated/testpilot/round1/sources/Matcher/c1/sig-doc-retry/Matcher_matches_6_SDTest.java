package ch.qos.logback.core.boolex;

import org.junit.Test;

import static org.junit.Assert.*;

public class Matcher_matches_6_SDTest {

    @Test
    public void testMatches() {
        // Create a concrete instance of Matcher (it is abstract in Logback)
        Matcher matcher = new Matcher() {};

        // Use the public API to set the regular‑expression pattern.
        // This ensures that the internal state of the matcher is correctly initialised.
        matcher.setRegex("^test.*$");   // matches strings that start with "test"

        // Initialise the matcher so that it compiles the pattern.
        matcher.start();

        // Positive case – the input satisfies the pattern.
        assertTrue("Input \"test123\" should match the pattern", matcher.matches("test123"));

        // Negative case – the input does not satisfy the pattern.
        assertFalse("Input \"foo\" should NOT match the pattern", matcher.matches("foo"));

        // Clean up.
        matcher.stop();
    }
}

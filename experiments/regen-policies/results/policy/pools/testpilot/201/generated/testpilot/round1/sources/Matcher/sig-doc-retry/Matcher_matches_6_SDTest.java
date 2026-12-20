package ch.qos.logback.core.boolex;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_matches_6_SDTest {

    @Test
    public void testMatches() throws Exception {
        // Arrange: create a Matcher that expects strings starting with "hello"
        // and ending with "world"
        Matcher matcher = new Matcher();

        // Logback components need a Context before they can be started.
        matcher.setContext(new ContextBase());

        matcher.setRegex("^hello.*world$");
        matcher.start(); // compile the pattern and mark the matcher as started

        // Act & Assert: a matching string should return true
        assertTrue("String should match the pattern", matcher.matches("hello wonderful world"));

        // Act & Assert: a non‑matching string should return false
        assertFalse("String should not match the pattern", matcher.matches("goodbye world"));

        // Act & Assert: an empty string does not match the pattern
        assertFalse("Empty string should not match the pattern", matcher.matches(""));

        // Clean up
        matcher.stop();
    }
}

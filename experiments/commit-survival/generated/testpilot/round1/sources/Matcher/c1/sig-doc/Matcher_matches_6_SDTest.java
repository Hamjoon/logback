package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Matcher_matches_6_SDTest {

    @Test
    public void testMatches() throws Exception {
        // Create a concrete instance of Matcher (it is not abstract in Logback)
        Matcher matcher = new Matcher() {};

        // Use reflection to inject a regular‑expression pattern.
        // The field name in the current Logback source is "regex".
        Field regexField = Matcher.class.getDeclaredField("regex");
        regexField.setAccessible(true);
        regexField.set(matcher, "^test.*$");   // matches strings that start with "test"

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

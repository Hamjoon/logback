package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Matcher#matches(String)}.
 */
public class Matcher_matches_6_SDTest {

    @Test
    public void testMatches() throws Exception {
        // Create a Matcher instance and configure it with a simple regular expression.
        Matcher matcher = new Matcher();

        // The Matcher needs a Context; we provide a mock because the implementation only
        // uses it for logging.
        Context mockContext = Mockito.mock(Context.class);
        matcher.setContext(mockContext);

        // The regex matches strings that start with "hello" followed by any characters.
        matcher.setRegex("^hello.*$");

        // Initialise the matcher (LifeCycle.start()) so that the pattern is compiled.
        matcher.start();

        // Positive case – the input satisfies the regular expression.
        assertTrue("Input should match the regex", matcher.matches("hello world"));

        // Negative case – the input does not satisfy the regular expression.
        assertFalse("Input should not match the regex", matcher.matches("goodbye world"));

        // Clean up.
        matcher.stop();
    }
}

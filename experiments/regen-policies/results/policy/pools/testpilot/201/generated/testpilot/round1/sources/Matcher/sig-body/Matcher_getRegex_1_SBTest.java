package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_SBTest {

    @Test
    public void testGetRegex() {
        // Create a Matcher instance
        Matcher matcher = new Matcher();

        // By default the regex should be null
        assertNull("Default regex should be null", matcher.getRegex());

        // Set a regex pattern
        String expectedRegex = "foo.*bar";
        matcher.setRegex(expectedRegex);

        // Verify that getRegex returns the pattern we set
        assertEquals("getRegex should return the pattern that was set", expectedRegex, matcher.getRegex());
    }
}

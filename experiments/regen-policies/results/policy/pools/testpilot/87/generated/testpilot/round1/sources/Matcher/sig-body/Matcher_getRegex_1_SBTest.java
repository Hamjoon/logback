package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_SBTest {

    @Test
    public void testGetRegex() {
        // Create a Matcher instance
        Matcher matcher = new Matcher();

        // Verify the default value is null
        assertNull("Regex should be null before it is set", matcher.getRegex());

        // Set a regex and verify that getRegex returns the same value
        String expectedRegex = "foo.*bar";
        matcher.setRegex(expectedRegex);
        assertEquals("getRegex should return the regex that was set", expectedRegex, matcher.getRegex());
    }
}

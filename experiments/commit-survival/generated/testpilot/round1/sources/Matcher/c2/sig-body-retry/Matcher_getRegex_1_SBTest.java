package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_SBTest {

    @Test
    public void testGetRegex() {
        // Create a concrete instance of the abstract generic Matcher class
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation; not relevant for getRegex()
                return false;
            }
        };

        // Define a regex pattern and set it on the matcher
        String expectedRegex = "test.*regex";
        matcher.setRegex(expectedRegex);

        // Verify that getRegex() returns the same pattern that was set
        assertEquals("The regex returned by getRegex() should match the one set via setRegex()",
                     expectedRegex, matcher.getRegex());
    }
}

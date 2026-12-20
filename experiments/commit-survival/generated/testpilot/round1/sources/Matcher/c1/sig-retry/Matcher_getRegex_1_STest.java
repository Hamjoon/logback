package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_STest {

    @Test
    public void testGetRegex() {
        // Create a minimal concrete Matcher implementation using a generic type.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // No real matching logic needed for this test.
                return false;
            }
        };

        // Define a regex pattern and assign it to the matcher.
        String expectedRegex = "abc\\d+";
        matcher.setRegex(expectedRegex);

        // Verify that getRegex() returns the pattern that was set.
        assertEquals("The regex returned by getRegex() should match the one set via setRegex()",
                     expectedRegex, matcher.getRegex());
    }
}

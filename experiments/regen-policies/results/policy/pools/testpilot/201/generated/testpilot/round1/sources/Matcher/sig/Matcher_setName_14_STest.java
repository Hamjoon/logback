package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_STest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher instance via an anonymous subclass
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // simple stub implementation – not relevant for setName testing
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before setName is called", matcher.getName());

        // Set a regular non‑empty name and verify
        matcher.setName("myMatcher");
        assertEquals("myMatcher", matcher.getName());

        // Set an empty string and verify that it is stored correctly
        matcher.setName("");
        assertEquals("", matcher.getName());

        // Set null and verify that the name becomes null again
        matcher.setName(null);
        assertNull("Name should be null after setting null", matcher.getName());
    }
}

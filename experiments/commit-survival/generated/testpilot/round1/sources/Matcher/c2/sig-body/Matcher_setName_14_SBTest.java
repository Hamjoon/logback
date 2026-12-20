package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher instance (Matcher is abstract)
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                return false;
            }
        };

        // Verify default name is null
        assertNull("Initial name should be null", matcher.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "firstMatcher";
        matcher.setName(firstName);
        assertEquals("Name should be set to firstMatcher", firstName, matcher.getName());

        // Change the name to another value
        String secondName = "secondMatcher";
        matcher.setName(secondName);
        assertEquals("Name should be updated to secondMatcher", secondName, matcher.getName());

        // Set the name to null and verify the field becomes null again
        matcher.setName(null);
        assertNull("Name should be null after setting null", matcher.getName());
    }
}

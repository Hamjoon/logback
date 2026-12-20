package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_STest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher instance (Matcher is abstract)
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // simple stub implementation
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before setting", matcher.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "firstName";
        matcher.setName(firstName);
        assertEquals("Name should be set to the value provided", firstName, matcher.getName());

        // Change the name to another value
        String secondName = "secondName";
        matcher.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, matcher.getName());

        // Finally, set the name to null and verify the getter reflects this
        matcher.setName(null);
        assertNull("Name should be null after setting null", matcher.getName());
    }
}

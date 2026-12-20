package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_STest {

    @Test
    public void testGetName() {
        // Create a concrete Matcher instance via an anonymous subclass
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // simple stub implementation
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", matcher.getName());

        // Set a name and verify that getName returns it
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals("getName should return the name set via setName", expectedName, matcher.getName());
    }
}

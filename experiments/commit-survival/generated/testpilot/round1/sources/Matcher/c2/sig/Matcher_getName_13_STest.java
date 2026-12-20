package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_STest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Matcher instance via an anonymous subclass.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // Simple stub implementation – not relevant for the name test.
                return false;
            }
        };

        // By default the name should be null.
        assertNull("Matcher name should be null before it is set", matcher.getName());

        // Set a name and verify that getName returns the same value.
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals("Matcher name should match the value set via setName()", expectedName, matcher.getName());
    }
}

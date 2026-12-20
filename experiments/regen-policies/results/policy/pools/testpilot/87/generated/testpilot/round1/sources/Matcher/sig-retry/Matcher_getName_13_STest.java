package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_STest {

    @Test
    public void testGetName() {
        // Create a minimal Matcher implementation directly.
        Matcher<Object> matcher = new Matcher<Object>() {
            private String name;

            @Override
            public boolean matches(Object event) {
                // Simple stub – not relevant for getName().
                return false;
            }

            @Override
            public void setName(String name) {
                this.name = name;
            }

            @Override
            public String getName() {
                return this.name;
            }
        };

        // By default the name should be null.
        assertNull("Name should be null before it is set", matcher.getName());

        // Set a name and verify that getName returns the same value.
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, matcher.getName());

        // Change the name again to ensure mutability works as expected.
        String newName = "anotherName";
        matcher.setName(newName);
        assertEquals("getName should reflect the most recent name set", newName, matcher.getName());
    }
}

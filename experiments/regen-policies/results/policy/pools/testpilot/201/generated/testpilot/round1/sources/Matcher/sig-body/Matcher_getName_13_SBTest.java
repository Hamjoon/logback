package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_SBTest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Matcher instance via an anonymous subclass
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean decide(Object event) {
                // Simple stub implementation – always returns false
                return false;
            }
        };

        // By default the name should be null
        assertNull("Name should be null before it is set", matcher.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, matcher.getName());
    }
}

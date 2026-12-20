package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_STest {

    @Test
    public void testGetName() {
        // Create a Matcher instance
        Matcher matcher = new Matcher();

        // By default the name should be null
        assertNull("Default name should be null", matcher.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "testMatcher";
        matcher.setName(expectedName);
        assertEquals("Name should match the value set via setName()", expectedName, matcher.getName());
    }
}

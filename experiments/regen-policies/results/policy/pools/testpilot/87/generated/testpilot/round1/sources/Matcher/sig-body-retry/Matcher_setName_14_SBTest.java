package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher implementation with the correct generic type
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);

        // Verify that the name was stored correctly
        assertEquals("Matcher#setName should store the supplied name",
                     expectedName, matcher.getName());
    }
}

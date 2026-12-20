package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_SBTest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Matcher instance
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // simple stub implementation
                return false;
            }
        };

        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);

        // Verify that getName returns the name that was set
        assertEquals(expectedName, matcher.getName());
    }
}

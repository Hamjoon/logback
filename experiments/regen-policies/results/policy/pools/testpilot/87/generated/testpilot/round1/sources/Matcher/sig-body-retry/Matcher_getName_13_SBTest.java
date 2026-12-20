package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_SBTest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Matcher instance (raw type, no generics)
        Matcher matcher = new Matcher() {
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

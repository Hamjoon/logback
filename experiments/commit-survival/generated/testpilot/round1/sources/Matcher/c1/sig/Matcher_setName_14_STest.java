package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_STest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher implementation
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                return false;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return false;
            }
        };

        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);

        // Verify that the name was stored correctly
        assertEquals(expectedName, matcher.getName());
    }
}

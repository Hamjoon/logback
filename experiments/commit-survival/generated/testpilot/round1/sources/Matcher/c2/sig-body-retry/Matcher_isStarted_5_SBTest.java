package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher instance with a generic type
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // Simple stub implementation; not used in this test
                return false;
            }
        };

        // Initially the matcher should not be started
        assertFalse("Matcher should be not started before start()", matcher.isStarted());

        // After calling start(), isStarted() must return true
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // After calling stop(), isStarted() must return false again
        matcher.stop();
        assertFalse("Matcher should be not started after stop()", matcher.isStarted());
    }
}

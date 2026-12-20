package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isStarted_5_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher implementation
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // trivial implementation for testing purposes
                return false;
            }
        };

        // Initially the matcher should not be started
        assertFalse("Matcher should be not started before start()", matcher.isStarted());

        // Start the matcher and verify the state
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Stop the matcher and verify the state again
        matcher.stop();
        assertFalse("Matcher should be not started after stop()", matcher.isStarted());
    }
}

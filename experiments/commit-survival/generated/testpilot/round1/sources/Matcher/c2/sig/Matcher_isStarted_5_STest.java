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
                // simple stub implementation
                return false;
            }
        };

        // Initially the matcher should not be started
        assertFalse("Matcher should be not started before start()", matcher.isStarted());

        // After start() it should report started
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // After stop() it should report not started again
        matcher.stop();
        assertFalse("Matcher should be not started after stop()", matcher.isStarted());
    }
}

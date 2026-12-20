package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_stop_4_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete Matcher implementation
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // simple deterministic implementation – not relevant for stop()
                return false;
            }
        };

        // Initially the matcher is not started
        assertFalse("Matcher should be stopped initially", matcher.isStarted());

        // Start the matcher and verify the state
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Stop the matcher and verify the state changes to stopped
        matcher.stop();
        assertFalse("Matcher should be stopped after stop()", matcher.isStarted());

        // Calling stop() again must be safe and leave the matcher stopped
        matcher.stop();
        assertFalse("Matcher should remain stopped after a second stop()", matcher.isStarted());
    }
}

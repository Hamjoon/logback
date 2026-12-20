package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Matcher_stop_4_STest {

    @Test
    public void testStop() {
        // Create a mock Matcher that calls real methods for start/stop/isStarted
        Matcher<Object> matcher = mock(Matcher.class, CALLS_REAL_METHODS);

        // Initially the matcher should not be started
        assertFalse("Matcher should be stopped initially", matcher.isStarted());

        // Start the matcher and verify the state changes to started
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Stop the matcher and verify the state changes to stopped
        matcher.stop();
        assertFalse("Matcher should be stopped after stop()", matcher.isStarted());

        // Stopping again should leave it stopped (idempotent)
        matcher.stop();
        assertFalse("Matcher should remain stopped after a second stop()", matcher.isStarted());
    }
}

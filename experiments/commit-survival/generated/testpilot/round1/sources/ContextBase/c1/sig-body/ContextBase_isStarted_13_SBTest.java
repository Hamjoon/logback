package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_isStarted_13_SBTest {

    @Test
    public void testIsStarted() {
        // Arrange: create a new ContextBase instance
        ContextBase context = new ContextBase();

        // Act & Assert: initially the context should not be started
        assertFalse("Context should not be started initially", context.isStarted());

        // Start the context
        context.start();

        // Verify that isStarted() now returns true
        assertTrue("Context should be started after calling start()", context.isStarted());

        // Stop the context
        context.stop();

        // Verify that isStarted() returns false again after stopping
        assertFalse("Context should not be started after calling stop()", context.isStarted());
    }
}

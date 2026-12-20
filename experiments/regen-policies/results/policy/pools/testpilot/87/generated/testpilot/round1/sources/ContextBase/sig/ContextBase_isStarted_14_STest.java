package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_isStarted_14_STest {

    @Test
    public void testIsStarted() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // By default the context should not be started
        assertFalse("Context should not be started initially", context.isStarted());

        // Start the context – this should flip the internal started flag
        context.start();

        // After start() the isStarted() method must return true
        assertTrue("Context should be started after calling start()", context.isStarted());

        // Stop the context – after stopping, isStarted() should return false again
        context.stop();
        assertFalse("Context should not be started after calling stop()", context.isStarted());
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_start_12_SBTest {

    @Test
    public void testStart() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Pre‑condition: the context should not be started yet
        assertFalse("Context should be not started before start()", context.isStarted());

        // Act: invoke start()
        context.start();

        // Assert: the started flag must be true
        assertTrue("Context should be started after start()", context.isStarted());

        // Additional sanity checks
        assertNotNull("StatusManager should be non‑null", context.getStatusManager());

        // Calling start() again must leave the context in the started state
        context.start();
        assertTrue("Context should remain started after a second start()", context.isStarted());
    }
}

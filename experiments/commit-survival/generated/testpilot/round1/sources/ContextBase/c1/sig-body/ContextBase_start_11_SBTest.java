package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_start_11_SBTest {

    @Test
    public void testStart() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Pre‑condition: the context must not be started yet
        assertFalse("Context should be not started before calling start()", context.isStarted());

        // Act: invoke the start method
        context.start();

        // Assert: after start() the context reports it is started
        assertTrue("Context should be started after calling start()", context.isStarted());

        // Additional sanity check: calling start() again should leave the state started
        context.start();
        assertTrue("Context should remain started after a second start() call", context.isStarted());
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_isStarted_13_STest {

    @Test
    public void testIsStarted() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Assert: initially the context is not started
        assertFalse("Context should not be started initially", context.isStarted());

        // Act: start the context
        context.start();

        // Assert: after start() the context reports started
        assertTrue("Context should be started after start()", context.isStarted());

        // Act: stop the context
        context.stop();

        // Assert: after stop() the context reports not started
        assertFalse("Context should not be started after stop()", context.isStarted());
    }
}

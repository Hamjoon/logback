package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_isStarted_14_SBTest {

    @Test
    public void testIsStarted() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act & Assert: initially the context should not be started
        assertFalse("Context should not be started before start() is called", context.isStarted());

        // Act: start the context
        context.start();

        // Assert: after start() the context should report started
        assertTrue("Context should be started after start() is called", context.isStarted());

        // Act: stop the context
        context.stop();

        // Assert: after stop() the context should report not started
        assertFalse("Context should not be started after stop() is called", context.isStarted());
    }
}

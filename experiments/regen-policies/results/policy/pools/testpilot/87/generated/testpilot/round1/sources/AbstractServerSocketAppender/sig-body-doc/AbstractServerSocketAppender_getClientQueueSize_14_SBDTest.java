package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getClientQueueSize_14_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to instantiate the abstract class and exercise the
     * {@code getClientQueueSize()} method.
     */
    private static class MinimalAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the actual appending behaviour.
        }
    }

    @Test
    public void testGetClientQueueSize() {
        // Arrange: create the concrete appender and configure a custom queue size.
        MinimalAppender appender = new MinimalAppender();
        int expectedQueueSize = 42;
        appender.setClientQueueSize(expectedQueueSize); // setter provided by the superclass

        // Act: retrieve the queue size via the method under test.
        int actualQueueSize = appender.getClientQueueSize();

        // Assert: the returned value must match the value we set.
        assertEquals("The client queue size returned by getClientQueueSize() should match the configured value.",
                     expectedQueueSize, actualQueueSize);
    }
}

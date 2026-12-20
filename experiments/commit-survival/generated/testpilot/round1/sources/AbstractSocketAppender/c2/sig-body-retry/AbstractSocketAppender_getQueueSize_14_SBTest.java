package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.PostProcessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBTest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete subclass of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }

            // The abstract method that the original test missed
            @Override
            protected PostProcessor<Object> getPST() {
                // Return a dummy post‑processor – null is acceptable for this test
                return null;
            }
        };

        // Verify the default queue size (implementation‑defined, but we just capture it)
        int defaultSize = appender.getQueueSize();

        // Change the queue size via the public setter
        int newSize = 123;
        appender.setQueueSize(newSize);

        // Assert that getQueueSize reflects the new value
        assertEquals("Queue size should match the value set via setQueueSize()", newSize, appender.getQueueSize());

        // Ensure the value actually changed from the default
        assertNotEquals("Queue size should differ from the default after setting a new value", defaultSize, appender.getQueueSize());
    }
}

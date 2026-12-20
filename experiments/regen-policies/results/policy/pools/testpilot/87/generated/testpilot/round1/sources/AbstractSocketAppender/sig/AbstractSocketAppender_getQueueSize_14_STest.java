package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable for the getter test
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default queue size (as defined in AbstractSocketAppender)
        int defaultQueueSize = appender.getQueueSize();
        assertEquals("Default queue size should be 0", 0, defaultQueueSize);

        // Change the queue size via the public setter and verify the getter reflects the change
        int newSize = 42;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should reflect the value set via setQueueSize()", newSize, appender.getQueueSize());

        // Another arbitrary value to ensure the getter works for different inputs
        newSize = 128;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should update correctly for subsequent calls", newSize, appender.getQueueSize());
    }
}

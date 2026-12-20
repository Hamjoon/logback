package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_STest {

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender}
     * that does nothing in {@link #append(Object)}. This allows us to
     * instantiate the abstract class and exercise its {@code getQueueSize}
     * and {@code setQueueSize} methods.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default queue size is a positive integer (implementation‑defined)
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be positive", defaultSize > 0);

        // Change the queue size and verify the getter reflects the new value
        int newSize = 42;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should match the value set via setQueueSize()", newSize, appender.getQueueSize());
    }
}

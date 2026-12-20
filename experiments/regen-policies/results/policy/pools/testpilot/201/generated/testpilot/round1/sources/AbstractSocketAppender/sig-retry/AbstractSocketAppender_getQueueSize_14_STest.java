package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_STest {

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender}
     * that does nothing in {@link #append(Object)} and provides a stub
     * implementation of the abstract {@code getPST()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }

        @Override
        protected PST getPST() {
            // Stub implementation – the PST is not needed for the queue‑size test
            return null;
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

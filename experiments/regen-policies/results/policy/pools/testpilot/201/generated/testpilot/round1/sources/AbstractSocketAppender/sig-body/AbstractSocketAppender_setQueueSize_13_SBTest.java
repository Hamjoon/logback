package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.util.concurrent.BlockingQueue;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SBTest {

    // Minimal concrete subclass of AbstractSocketAppender for testing purposes
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected BlockingQueue<Object> getQueue() {
            // Not needed for this test
            return null;
        }

        // Expose the protected queueSize field for verification
        public int getQueueSizeValue() {
            return this.queueSize;
        }
    }

    @Test
    public void testSetQueueSize() {
        TestAppender appender = new TestAppender();

        // Verify the default queue size is the initial value (usually 256 in Logback)
        int defaultQueueSize = appender.getQueueSizeValue();
        assertTrue("Default queue size should be positive", defaultQueueSize > 0);

        // Set a new queue size and verify the setter updates the field correctly
        int newSize = 123;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should be updated by setQueueSize", newSize, appender.getQueueSizeValue());

        // Changing to another value should also work
        int anotherSize = 7;
        appender.setQueueSize(anotherSize);
        assertEquals("Queue size should reflect the latest set value", anotherSize, appender.getQueueSizeValue());
    }
}

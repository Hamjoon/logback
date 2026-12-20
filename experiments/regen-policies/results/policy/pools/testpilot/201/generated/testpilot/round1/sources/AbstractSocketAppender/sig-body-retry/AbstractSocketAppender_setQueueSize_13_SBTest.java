package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.OutputStream;
import java.lang.reflect.Field;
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

        @Override
        protected OutputStream getPST() {
            // Not needed for this test
            return null;
        }
    }

    /** Helper to read the private {@code queueSize} field via reflection. */
    private static int getQueueSizeValue(AbstractSocketAppender<?> appender) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField("queueSize");
        f.setAccessible(true);
        return (int) f.get(appender);
    }

    @Test
    public void testSetQueueSize() throws Exception {
        TestAppender appender = new TestAppender();

        // Verify the default queue size is the initial value (usually 256 in Logback)
        int defaultQueueSize = getQueueSizeValue(appender);
        assertTrue("Default queue size should be positive", defaultQueueSize > 0);

        // Set a new queue size and verify the setter updates the field correctly
        int newSize = 123;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should be updated by setQueueSize", newSize, getQueueSizeValue(appender));

        // Changing to another value should also work
        int anotherSize = 7;
        appender.setQueueSize(anotherSize);
        assertEquals("Queue size should reflect the latest set value", anotherSize, getQueueSizeValue(appender));
    }
}

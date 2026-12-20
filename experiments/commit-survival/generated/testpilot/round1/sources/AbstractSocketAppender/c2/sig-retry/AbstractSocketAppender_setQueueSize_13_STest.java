package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code setQueueSize(int)}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0; // dummy port – the socket is never opened in this test
        }

        @Override
        protected InetAddress getRemoteAddress() {
            return null; // not used for this test
        }

        @Override
        protected int getRemotePort() {
            return 0; // not used for this test
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null; // not needed for this test
        }

        @Override
        public void start() {
            // Call the superclass implementation which creates the internal queue.
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the queue‑size test.
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // Access the private 'queueSize' field via reflection.
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);

        // Verify the default value (Logback's default is 256).
        int defaultQueueSize = (int) queueSizeField.get(appender);
        assertTrue("Default queue size should be positive", defaultQueueSize > 0);

        // Change the queue size.
        int newSize = 42;
        appender.setQueueSize(newSize);
        int afterSetSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize field should reflect the value passed to setQueueSize", newSize, afterSetSize);

        // Start the appender so that the internal queue is created using the new size.
        appender.start();

        // Access the private 'eventQueue' field.
        Field queueField = AbstractSocketAppender.class.getDeclaredField("eventQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> eventQueue = (BlockingQueue<Object>) queueField.get(appender);
        assertNotNull("eventQueue should be instantiated after start()", eventQueue);

        // The remaining capacity of a newly created LinkedBlockingQueue equals its capacity.
        int remainingCapacity = eventQueue.remainingCapacity();
        assertEquals("The internal queue should have the capacity that was set via setQueueSize",
                newSize, remainingCapacity);
    }
}

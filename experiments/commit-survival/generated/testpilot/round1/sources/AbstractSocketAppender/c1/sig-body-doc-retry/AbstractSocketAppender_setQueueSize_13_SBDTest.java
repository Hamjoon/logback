package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.concurrent.BlockingDeque;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that supplies dummy values for the abstract methods. This allows us to
     * instantiate the class and inspect its internal state via reflection.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public SocketAddress getRemoteSocketAddress() {
            return null;
        }

        // The following methods are not abstract in the current Logback version,
        // but they were present in older releases. They are kept here without
        // @Override to avoid compilation errors on newer versions.
        public String getRemoteSocketAddressString() {
            return null;
        }

        public String getRemoteHostString() {
            return null;
        }

        public String getRemotePortString() {
            return null;
        }

        public String getRemoteAddressString() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – the test only cares about queue handling.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected Duration getShutdownTimeout() {
            // Duration.ZERO may not exist in all Logback versions.
            return new Duration(0L);
        }

        @Override
        protected void closeOutputStream() {
            // No‑op.
        }

        @Override
        protected void closeSocket() {
            // No‑op.
        }

        @Override
        protected void closeWriter() {
            // No‑op.
        }

        @Override
        protected void close() {
            // No‑op.
        }

        @Override
        protected void startWriter() {
            // No‑op.
        }

        @Override
        protected void startSocket() {
            // No‑op.
        }

        @Override
        protected void startOutputStream() {
            // No‑op.
        }

        @Override
        protected Object postProcessEvent(Object event) {
            // In a real appender this could transform the event; for the test we just return it.
            return event;
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        DummySocketAppender appender = new DummySocketAppender();

        // Access the private fields we want to inspect.
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. queueSize = 0  → synchronous mode, deque must be null.
        // -----------------------------------------------------------------
        appender.setQueueSize(0);
        int queueSizeZero = (int) queueSizeField.get(appender);
        Object dequeZero = dequeField.get(appender);

        assertEquals("queueSize should be set to 0", 0, queueSizeZero);
        assertNull("deque must be null when queueSize is 0", dequeZero);

        // -----------------------------------------------------------------
        // 2. queueSize = 5  → asynchronous mode, deque must be created with
        //    the requested capacity.
        // -----------------------------------------------------------------
        appender.setQueueSize(5);
        int queueSizeFive = (int) queueSizeField.get(appender);
        Object dequeObj = dequeField.get(appender);

        assertEquals("queueSize should be set to 5", 5, queueSizeFive);
        assertNotNull("deque must be instantiated when queueSize > 0", dequeObj);
        assertTrue("deque should be a BlockingDeque", dequeObj instanceof BlockingDeque);

        @SuppressWarnings("unchecked")
        BlockingDeque<Object> deque = (BlockingDeque<Object>) dequeObj;

        // The deque is empty immediately after creation.
        assertEquals("deque should be empty after creation", 0, deque.size());

        // The remaining capacity should equal the configured queueSize.
        assertEquals("deque remaining capacity must match queueSize", 5, deque.remainingCapacity());
    }
}

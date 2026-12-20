package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.concurrent.BlockingDeque;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} that
     * supplies dummy values for the abstract methods. This allows us to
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

        @Override
        public String getRemoteSocketAddressString() {
            return null;
        }

        @Override
        public String getRemoteHostString() {
            return null;
        }

        @Override
        public String getRemotePortString() {
            return null;
        }

        @Override
        public String getRemoteAddressString() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the test – we are only interested in queue handling.
        }

        @Override
        protected void start() {
            // Use the default start logic from AppenderBase.
            super.start();
        }

        @Override
        protected void stop() {
            // Use the default stop logic from AppenderBase.
            super.stop();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected Duration getShutdownTimeout() {
            return Duration.ZERO;
        }

        @Override
        protected void closeOutputStream() {
            // No‑op – we never open a real socket.
        }

        @Override
        protected void closeSocket() {
            // No‑op – we never open a real socket.
        }

        @Override
        protected void closeWriter() {
            // No‑op – we never open a real writer.
        }

        @Override
        protected void close() {
            // No‑op – we never open a real resource.
        }

        @Override
        protected void startWriter() {
            // No‑op – we never open a real writer.
        }

        @Override
        protected void startSocket() {
            // No‑op – we never open a real socket.
        }

        @Override
        protected void startOutputStream() {
            // No‑op – we never open a real output stream.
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

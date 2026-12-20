package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingDeque;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that exposes the protected {@code deque} field for verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // expose the deque for the test
        BlockingDeque<Object> getDeque() {
            return this.deque;
        }

        // -----------------------------------------------------------------
        // Abstract methods – provide dummy implementations sufficient for the test
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return "";
        }

        @Override
        public String getRemoteHostString() {
            return "";
        }

        @Override
        public String getRemotePortString() {
            return "";
        }

        @Override
        public String getRemoteAddressString() {
            return "";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public void start() {
            // No‑op – not needed for this test
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<Object> encoder) {
            // No‑op – not needed for this test
        }

        @Override
        public void setLayout(ch.qos.logback.core.Layout<Object> layout) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // No‑op – not needed for this test
        }

        @Override
        public void setName(String name) {
            // No‑op – not needed for this test
        }

        @Override
        public void setFilter(ch.qos.logback.core.filter.Filter<Object> filter) {
            // No‑op – not needed for this test
        }

        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) {
            // No‑op – not needed for this test
        }

        @Override
        public void clearAllFilters() {
            // No‑op – not needed for this test
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> pst) {
            // No‑op – not needed for this test
        }

        @Override
        public void setDuration(Duration duration) {
            // No‑op – not needed for this test
        }

        @Override
        public void setCloseUtil(CloseUtil closeUtil) {
            // No‑op – not needed for this test
        }
    }

    @Test
    public void testSetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // 1. queueSize = 0 → synchronous mode, deque should be null
        appender.setQueueSize(0);
        assertNull("Deque must be null when queueSize is 0 (synchronous mode).",
                appender.getDeque());

        // 2. queueSize > 0 → asynchronous mode, deque should be created with the given capacity
        final int capacity = 5;
        appender.setQueueSize(capacity);
        BlockingDeque<Object> deque = appender.getDeque();
        assertNotNull("Deque must be non‑null when queueSize > 0.", deque);
        assertEquals("Deque remaining capacity must equal the configured queueSize.",
                capacity, deque.remainingCapacity());

        // 3. Verify that the deque respects its capacity
        for (int i = 0; i < capacity; i++) {
            assertTrue("Deque should accept element #" + (i + 1), deque.offer(new Object()));
        }
        // The deque is now full; further offers must fail
        assertFalse("Deque must reject elements when full.", deque.offer(new Object()));

        // 4. Negative queueSize should result in IllegalArgumentException
        try {
            appender.setQueueSize(-1);
            fail("Expected IllegalArgumentException for negative queueSize.");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingDeque;
import java.net.InetAddress;
import java.net.SocketAddress;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.filter.Filter;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that exposes the private {@code deque} field via reflection for verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /** Access the private {@code deque} field of {@link AbstractSocketAppender}. */
        @SuppressWarnings("unchecked")
        BlockingDeque<Object> getDeque() {
            try {
                java.lang.reflect.Field f = AbstractSocketAppender.class.getDeclaredField("deque");
                f.setAccessible(true);
                return (BlockingDeque<Object>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // Implement all abstract members with dummy behaviour – they are not
        // needed for the queue‑size test.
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
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void setEncoder(Encoder<Object> encoder) {
            // no‑op
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public void setFilter(Filter<Object> filter) {
            // no‑op
        }

        @Override
        public void addFilter(Filter<Object> newFilter) {
            // no‑op
        }

        @Override
        public void clearAllFilters() {
            // no‑op
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> pst) {
            // no‑op
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        public void setDuration(Duration duration) {
            // no‑op
        }

        @Override
        public void setCloseUtil(CloseUtil closeUtil) {
            // no‑op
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

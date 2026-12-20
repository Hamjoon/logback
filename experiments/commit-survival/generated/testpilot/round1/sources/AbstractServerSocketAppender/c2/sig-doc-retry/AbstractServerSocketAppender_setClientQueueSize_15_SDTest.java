package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ServerSocketFactory;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that provides no‑op implementations for all abstract members.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void buildServerSocketFactory() {
            // no‑op for testing
        }

        @Override
        protected ServerSocketFactory getPST() {
            // no‑op for testing – returning null is acceptable for this test
            return null;
        }
    }

    @Test
    public void testSetClientQueueSize() {
        // Create the concrete test appender.
        AbstractServerSocketAppender<Object> appender = new TestAppender();

        // The default queue size is defined in the class (normally 256). Verify it is positive.
        assertTrue("Default clientQueueSize should be > 0",
                appender.getClientQueueSize() > 0);

        // Change the queue size and verify the field is updated via the public getter.
        int newSize = 512;
        appender.setClientQueueSize(newSize);
        assertEquals("clientQueueSize should be updated by setClientQueueSize",
                newSize, appender.getClientQueueSize());
    }
}

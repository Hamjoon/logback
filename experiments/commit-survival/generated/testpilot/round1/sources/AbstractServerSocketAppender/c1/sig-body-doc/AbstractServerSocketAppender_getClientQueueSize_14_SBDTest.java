package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getClientQueueSize_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op for test
        }

        @Override
        protected void preProcessEvent(Object event) {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    @Test
    public void testGetClientQueueSize() {
        TestAppender appender = new TestAppender();

        // Choose an arbitrary queue size and set it via the public setter.
        int expectedQueueSize = 57;
        appender.setClientQueueSize(expectedQueueSize);

        // Verify that the getter returns the same value that was set.
        assertEquals("The client queue size returned by getClientQueueSize() should match the value set via setClientQueueSize().",
                     expectedQueueSize,
                     appender.getClientQueueSize());
    }
}

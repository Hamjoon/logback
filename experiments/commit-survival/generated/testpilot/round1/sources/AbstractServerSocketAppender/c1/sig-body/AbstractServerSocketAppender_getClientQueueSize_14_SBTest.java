package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getClientQueueSize_14_SBTest {

    /**
     * Concrete subclass that allows us to instantiate the abstract
     * {@link AbstractServerSocketAppender}. All abstract methods are given
     * no‑op implementations because they are irrelevant for this test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        public int getServerPort() {
            return 0; // dummy value
        }

        @Override
        public void start() {
            // delegate to super to keep lifecycle consistent
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testGetClientQueueSize() {
        TestAppender appender = new TestAppender();

        // By default the client queue size should be 0 (the field's initial value).
        assertEquals("Default clientQueueSize should be 0", 0, appender.getClientQueueSize());

        // Use the public setter (if present) to change the value.
        // The AbstractServerSocketAppender defines a setter named setClientQueueSize.
        appender.setClientQueueSize(7);
        assertEquals("clientQueueSize should reflect the value set via setter", 7, appender.getClientQueueSize());

        // Directly modify the protected field to ensure the getter reads the field,
        // not a cached copy.
        appender.clientQueueSize = 15;
        assertEquals("clientQueueSize should reflect direct field modification", 15, appender.getClientQueueSize());
    }
}

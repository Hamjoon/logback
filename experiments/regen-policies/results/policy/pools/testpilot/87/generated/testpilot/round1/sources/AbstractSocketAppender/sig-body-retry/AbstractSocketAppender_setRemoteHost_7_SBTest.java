package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.QueueFactory;
import org.junit.Test;

import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        // -----------------------------------------------------------------
        // Implement the abstract methods required by AbstractSocketAppender.
        // They are not needed for this test, so we simply return null.
        // -----------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected RemoteHostResolver getRemoteHostResolver() {
            return null;
        }

        @Override
        protected ConnectionSource getConnectionSource() {
            return null;
        }

        @Override
        protected SocketConnector getSocketConnector() {
            return null;
        }

        @Override
        protected Duration getReconnectionDelay() {
            return null;
        }

        @Override
        protected QueueFactory<Object> getQueueFactory() {
            return null;
        }

        @Override
        protected BlockingQueue<Object> getQueue() {
            return null;
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestAppender appender = new TestAppender();

        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);

        // AbstractSocketAppender provides a public getter for the host.
        assertEquals("Remote host should be set correctly via setRemoteHost",
                expectedHost, appender.getRemoteHost());
    }
}

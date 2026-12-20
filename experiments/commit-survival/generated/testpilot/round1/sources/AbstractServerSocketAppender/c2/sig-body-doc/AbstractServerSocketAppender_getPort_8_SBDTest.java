package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getPort()} method.
     */
    private static class DummyServerSocketAppender extends AbstractServerSocketAppender<Object> {

        // AbstractServerSocketAppender requires a concrete implementation of
        // the following abstract methods. For the purpose of this test they can be no‑ops.
        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        protected void postProcess(Object eventObject) {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testGetPort() {
        DummyServerSocketAppender appender = new DummyServerSocketAppender();

        // By default the port should be 0 (the value used by AbstractServerSocketAppender)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("getPort should return the value set via setPort", expectedPort, appender.getPort());
    }
}

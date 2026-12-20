package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that does nothing in {@link #append(Object)}. This allows us to
     * instantiate the abstract class and exercise its {@code getPort()} logic.
     */
    private static class DummyServerSocketAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the socket handling.
        }
    }

    @Test
    public void testGetPort() {
        DummyServerSocketAppender appender = new DummyServerSocketAppender();

        // Use port 0 so the OS picks an available free port.
        appender.setPort(0);

        // Starting the appender should create and bind a ServerSocket.
        appender.start();

        try {
            int boundPort = appender.getPort();

            // When the server socket is successfully bound the port must be > 0.
            assertTrue("Port should be a positive number after start()", boundPort > 0);
        } finally {
            // Ensure resources are released even if the assertion fails.
            appender.stop();
        }
    }
}

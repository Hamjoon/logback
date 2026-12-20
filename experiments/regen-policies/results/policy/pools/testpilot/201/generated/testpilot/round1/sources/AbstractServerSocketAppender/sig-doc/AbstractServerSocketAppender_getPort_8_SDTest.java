package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SDTest {

    @Test
    public void testGetPort() throws Exception {
        // Create a minimal concrete implementation of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we are only interested in the socket handling.
            }
        };

        // Let the OS choose an available port (0 means any free port).
        appender.setPort(0);
        // Start the appender – this should bind a ServerSocket.
        appender.start();

        try {
            int port = appender.getPort();

            // The port must be a positive number after the socket is bound.
            assertTrue("Port should be > 0 after start", port > 0);

            // Subsequent calls must return the same value.
            assertEquals("Subsequent getPort() calls should be consistent", port, appender.getPort());
        } finally {
            // Ensure resources are released even if the assertions fail.
            appender.stop();
        }
    }
}

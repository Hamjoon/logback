package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that satisfies all abstract methods. The {@code getPST()} method is
     * irrelevant for this test, so it simply returns {@code null}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the socket handling logic.
        }

        @Override
        protected PST getPST() {
            // The server‑thread creation is not exercised in this test.
            return null;
        }
    }

    @Test
    public void testGetPort() throws Exception {
        // Use the concrete test appender.
        AbstractServerSocketAppender<Object> appender = new TestAppender();

        // 0 lets the OS pick a free port.
        appender.setPort(0);
        // Starting the appender binds the ServerSocket.
        appender.start();

        try {
            int port = appender.getPort();

            // After start the port must be a positive number.
            assertTrue("Port should be > 0 after start", port > 0);

            // Subsequent calls must return the same value.
            assertEquals("Subsequent getPort() calls should be consistent",
                         port, appender.getPort());
        } finally {
            // Ensure the socket is closed even if an assertion fails.
            appender.stop();
        }
    }
}

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;
import ch.qos.logback.core.net.server.ProtocolServerTransport;

/**
 * Tests for {@link AbstractServerSocketAppender#getPort()}.
 */
public class AbstractServerSocketAppender_getPort_8_SDTest {

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} that
     * creates a real {@link ServerSocket} on the configured port.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        /** Holds the server socket created by this appender. */
        private ServerSocket serverSocket;

        @Override
        protected void startServer() throws Exception {
            // Bind to the configured port (0 = any free port)
            serverSocket = new ServerSocket(getPort());
        }

        @Override
        protected void stopServer() throws Exception {
            if (serverSocket != null) {
                serverSocket.close();
            }
        }

        @Override
        protected ServerSocket getServerSocket() {
            return serverSocket;
        }

        /**
         * The current version of {@link AbstractServerSocketAppender} declares an
         * abstract {@code getPST()} method. It is not needed for this test, so we
         * simply return {@code null}.
         */
        @Override
        protected ProtocolServerTransport getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the socket handling.
        }
    }

    @Test
    public void testGetPort() throws Exception {
        TestAppender appender = new TestAppender();

        // Ask the OS to allocate an arbitrary free port.
        appender.setPort(0);
        appender.start();

        try {
            int port = appender.getPort();

            // The OS should have assigned a positive, non‑zero port number.
            assertTrue("Port should be > 0 when a ServerSocket is bound", port > 0);

            // The returned port must match the actual ServerSocket's local port.
            assertEquals("Returned port must equal the ServerSocket's local port",
                    appender.getServerSocket().getLocalPort(), port);
        } finally {
            // Ensure resources are released even if the assertions fail.
            appender.stop();
        }
    }
}

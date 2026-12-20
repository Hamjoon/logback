package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setPort_9_SBDTest {

    /**
     * Concrete subclass of AbstractServerSocketAppender that exposes the
     * protected {@code port} field via a public accessor. All abstract
     * methods are implemented with no‑op stubs because they are irrelevant
     * for the {@code setPort} behaviour under test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteHostName() {
            return null;
        }

        /** Exposes the protected {@code port} field for verification. */
        public int getPortValue() {
            return this.port;
        }
    }

    @Test
    public void testSetPort() {
        TestAppender appender = new TestAppender();

        // Verify default port (should be 0 as per Java default for int)
        assertEquals(0, appender.getPortValue());

        // Set a specific port and verify that the internal field is updated.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPortValue());

        // Changing the port again should reflect the new value.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals(anotherPort, appender.getPortValue());
    }
}

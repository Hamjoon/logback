package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getClientQueueSize_14_STest {

    /**
     * Simple concrete implementation of the abstract class so that we can
     * instantiate it and exercise the {@code getClientQueueSize()} method.
     */
    private static class MyAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void startServer() {
            // No‑op for test
        }

        @Override
        public void stopServer() {
            // No‑op for test
        }

        @Override
        public int getPort() {
            return 0;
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
    }

    @Test
    public void testGetClientQueueSize() {
        MyAppender appender = new MyAppender();

        // Verify the default (implementation‑specific) value is non‑negative
        int defaultSize = appender.getClientQueueSize();
        assertTrue("Default client queue size should be >= 0", defaultSize >= 0);

        // Set a custom size and verify the getter returns the same value
        int expectedSize = 256;
        appender.setClientQueueSize(expectedSize);
        assertEquals("Getter should return the size set via the setter",
                     expectedSize, appender.getClientQueueSize());
    }
}

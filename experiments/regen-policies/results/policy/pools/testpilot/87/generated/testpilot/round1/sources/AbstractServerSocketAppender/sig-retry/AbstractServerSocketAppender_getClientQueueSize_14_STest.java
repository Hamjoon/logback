package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test class for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 * <p>
 * The original test failed because {@code AbstractServerSocketAppender} defines an
 * additional abstract method {@code getPST()} that was not implemented in the
 * concrete test subclass.  The test subclass now implements this method (returning
 * {@code null} – which is acceptable for the purpose of this test) and therefore
 * can be instantiated.
 * </p>
 */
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

        /**
         * The missing abstract method from {@link AbstractServerSocketAppender}.
         * For the purposes of this test the concrete implementation can simply
         * return {@code null}.
         */
        @Override
        public PST getPST() {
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

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that exposes the protected {@code getInetAddress()} method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // --------------------------------------------------------------------
        // Abstract methods required by AbstractServerSocketAppender
        // --------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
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
        public String getRemoteAddress() {
            return null;
        }

        @Override
        public void setRemoteHost(String remoteHost) {
            // no‑op
        }

        @Override
        public void setRemotePort(int remotePort) {
            // no‑op
        }

        @Override
        public void setRemoteAddress(String remoteAddress) {
            // no‑op
        }

        /**
         * AbstractServerSocketAppender defines an abstract {@code getPST()} method
         * that returns the {@link PreSerializationTransformer}. For the purpose of
         * this test we can simply return {@code null}.
         */
        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }

        // --------------------------------------------------------------------
        // Helper that simply forwards to the protected method under test.
        // --------------------------------------------------------------------
        InetAddress invokeGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws UnknownHostException {
        TestAppender appender = new TestAppender();

        // Case 1: address not set (null) → should return null.
        appender.setAddress(null);
        assertNull("When address is null, getInetAddress() must return null",
                appender.invokeGetInetAddress());

        // Case 2: address set to a numeric IP string.
        String ip = "127.0.0.1";
        appender.setAddress(ip);
        InetAddress resultIp = appender.invokeGetInetAddress();
        assertNotNull("Result should not be null for a valid IP address", resultIp);
        assertEquals("InetAddress should match the supplied IP",
                InetAddress.getByName(ip), resultIp);

        // Case 3: address set to a host name (e.g., localhost).
        String host = "localhost";
        appender.setAddress(host);
        InetAddress resultHost = appender.invokeGetInetAddress();
        assertNotNull("Result should not be null for a valid host name", resultHost);
        assertEquals("InetAddress should match the supplied host name",
                InetAddress.getByName(host), resultHost);
    }
}

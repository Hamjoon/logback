package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SocketFactory;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SBDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getInetAddress()}
     * method for testing and provides dummy implementations for the abstract
     * methods required by {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        /** expose the protected method as public for the test */
        public InetAddress callGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract members required by the
        // superclass. They are not used by the test, so simple stub values
        // are sufficient.
        // -----------------------------------------------------------------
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
        public String getRemoteAddress() {
            return null;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public java.net.Socket getRemoteSocket() {
            return null;
        }

        @Override
        public SocketFactory getRemoteSocketFactory() {
            return null;
        }

        @Override
        public ProtocolServerThread getPST() {
            return null;
        }

        // The following method is required by AppenderBase but has no
        // relevance for this test.
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no address is configured, getInetAddress() should return null.
        appender.setAddress(null);
        assertNull("InetAddress should be null when address property is not set",
                appender.callGetInetAddress());

        // 2. When a valid address is configured, getInetAddress() should resolve it.
        String host = "127.0.0.1";
        appender.setAddress(host);
        InetAddress resolved = appender.callGetInetAddress();

        assertNotNull("InetAddress should not be null for a valid address", resolved);
        assertEquals("Resolved InetAddress does not match expected value",
                InetAddress.getByName(host), resolved);
    }
}

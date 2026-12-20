package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to control the value returned by {@code getAddress()} and
     * satisfies all abstract members of the base class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private String address;

        @Override
        public String getAddress() {
            return address;
        }

        @Override
        public void setAddress(String address) {
            this.address = address;
        }

        @Override
        public int getPort() {
            // Port is irrelevant for the getInetAddress() test.
            return 0;
        }

        /**
         * The abstract {@code getPST()} method in {@link AbstractServerSocketAppender}
         * is not used by the test, so we simply return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testGetInetAddress() throws UnknownHostException {
        TestAppender appender = new TestAppender();

        // Case 1: address is null → getInetAddress() should return null.
        appender.setAddress(null);
        assertNull("InetAddress should be null when address is null", appender.getInetAddress());

        // Case 2: address is a valid host name / IP string → getInetAddress() should resolve it.
        String host = "127.0.0.1";
        appender.setAddress(host);
        InetAddress expected = InetAddress.getByName(host);
        InetAddress actual = appender.getInetAddress();
        assertEquals("InetAddress should match the resolved address for '" + host + "'",
                expected, actual);
    }
}

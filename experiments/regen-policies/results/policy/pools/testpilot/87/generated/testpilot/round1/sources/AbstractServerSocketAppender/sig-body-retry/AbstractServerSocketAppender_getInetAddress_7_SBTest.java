package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getInetAddress()} method
     * for testing purposes and provides a stub implementation of the abstract {@code getPST()}
     * method required by {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        /**
         * Stub implementation of the abstract {@code getPST()} method.
         * The real {@code AbstractServerSocketAppender} uses this to obtain a
         * {@link ProtocolServerTransport}, but for the purpose of testing
         * {@code getInetAddress()} we can safely return {@code null}.
         */
        @Override
        protected ProtocolServerTransport getPST() {
            return null;
        }

        /**
         * Public wrapper around the protected method we want to test.
         */
        public InetAddress publicGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no address is configured, the method should return null.
        assertNull("Expected null when address is not set", appender.publicGetInetAddress());

        // 2. When a valid address is configured, the method should return the corresponding InetAddress.
        String validHost = "127.0.0.1";
        appender.setAddress(validHost);
        InetAddress expected = InetAddress.getByName(validHost);
        InetAddress actual = appender.publicGetInetAddress();
        assertEquals("InetAddress should match the configured host", expected, actual);

        // 3. When an invalid host name is configured, the method must throw UnknownHostException.
        appender.setAddress("nonexistent.invalid.host");
        try {
            appender.publicGetInetAddress();
            fail("Expected UnknownHostException for an invalid host name");
        } catch (UnknownHostException e) {
            // Expected path – test passes.
        }
    }
}

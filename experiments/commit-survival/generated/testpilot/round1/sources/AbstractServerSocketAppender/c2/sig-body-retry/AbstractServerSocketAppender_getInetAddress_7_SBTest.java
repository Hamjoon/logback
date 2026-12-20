package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Test for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_SBTest {

    /**
     * Minimal concrete subclass exposing the protected {@code getInetAddress()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /**
         * The abstract {@code getPST()} method from {@link AbstractServerSocketAppender}
         * must be implemented. For the purpose of this test it can safely return {@code null}
         * because the method under test does not depend on it.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        /**
         * Calls the protected {@code getInetAddress()} method of the superclass.
         */
        public InetAddress callGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no address is configured, the method should return null.
        assertNull("InetAddress should be null when address is not set", appender.callGetInetAddress());

        // 2. When a valid IP address string is set, the method should return the corresponding InetAddress.
        appender.setAddress("127.0.0.1");
        InetAddress inet = appender.callGetInetAddress();
        assertNotNull("InetAddress should not be null for a valid IP address", inet);
        assertEquals("127.0.0.1", inet.getHostAddress());

        // 3. When a hostname is set, the method should resolve it to a non‑null InetAddress.
        appender.setAddress("localhost");
        InetAddress inetHost = appender.callGetInetAddress();
        assertNotNull("InetAddress should resolve a valid hostname", inetHost);
        // The exact host address may be IPv4 or IPv6; we only assert that it is non‑null.
        assertNotNull("Resolved host address must not be null", inetHost.getHostAddress());
    }
}

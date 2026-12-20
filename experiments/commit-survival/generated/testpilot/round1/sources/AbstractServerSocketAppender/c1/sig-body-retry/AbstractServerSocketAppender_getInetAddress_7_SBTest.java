package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Test for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_SBTest {

    /**
     * Concrete subclass exposing the protected {@code getInetAddress()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing.
        }

        /**
         * The abstract {@code getPST()} method must be implemented; it is not used in this test,
         * so we simply return {@code null}.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        /**
         * Public wrapper to invoke the protected method.
         */
        public InetAddress publicGetInetAddress() throws UnknownHostException {
            return getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no address is configured, the method should return null.
        assertNull("InetAddress should be null when address is not set", appender.publicGetInetAddress());

        // 2. When a numeric IP address is configured, it should be resolved correctly.
        appender.setAddress("127.0.0.1");
        InetAddress ipAddr = appender.publicGetInetAddress();
        assertNotNull("InetAddress should not be null for a valid IP", ipAddr);
        assertEquals("127.0.0.1", ipAddr.getHostAddress());

        // 3. When a host name is configured, it should be resolved (e.g., localhost).
        appender.setAddress("localhost");
        InetAddress hostAddr = appender.publicGetInetAddress();
        assertNotNull("InetAddress should not be null for a valid host name", hostAddr);
        // localhost may resolve to IPv4 or IPv6; accept either.
        assertThat(hostAddr.getHostName(),
                Matchers.anyOf(Matchers.is("localhost"),
                               Matchers.is("127.0.0.1"),
                               Matchers.is("::1")));
    }
}

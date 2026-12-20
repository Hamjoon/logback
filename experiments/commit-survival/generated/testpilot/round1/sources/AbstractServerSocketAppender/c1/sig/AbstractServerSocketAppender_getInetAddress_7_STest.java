package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Concrete subclass that makes the protected {@code getInetAddress()} method
     * accessible for testing. The abstract {@code append} method is implemented
     * trivially because it is not needed for this test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no remote host is configured the method should return null.
        assertNull("InetAddress should be null when remoteHost is not set", appender.getInetAddress());

        // 2. When a valid host name / IP is set, the method must resolve it.
        appender.setRemoteHost("127.0.0.1");
        InetAddress resolved = appender.getInetAddress();
        assertNotNull("InetAddress must not be null for a valid host", resolved);
        assertEquals("127.0.0.1", resolved.getHostAddress());

        // 3. An unknown host must cause UnknownHostException.
        appender.setRemoteHost("non.existent.host.that.cannot.be.resolved");
        try {
            appender.getInetAddress();
            fail("Expected UnknownHostException for an unresolvable host");
        } catch (UnknownHostException expected) {
            // expected path – test passes
        }
    }
}

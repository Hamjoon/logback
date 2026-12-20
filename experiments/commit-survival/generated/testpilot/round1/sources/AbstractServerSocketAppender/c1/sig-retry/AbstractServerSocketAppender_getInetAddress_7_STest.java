package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Concrete subclass that makes the protected {@code getInetAddress()} method
     * accessible for testing. The abstract {@code append} method is implemented
     * trivially because it is not needed for this test.  In addition we provide
     * a {@code setRemoteHost(String)} helper that uses reflection to set the
     * {@code remoteHost} field defined in {@link AbstractServerSocketAppender},
     * because that field is package‑private in the original class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public void start() {
            // no‑op – not needed for this test
        }

        @Override
        public void stop() {
            // no‑op – not needed for this test
        }

        /**
         * The original abstract class declares an abstract {@code getPST()} method.
         * In the concrete {@code ServerSocketAppender} implementation it returns a
         * {@link ServerSocket}.  For the purpose of this test we can safely return
         * {@code null}.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }

        /**
         * Helper that sets the {@code remoteHost} field of the superclass.
         * The field is not exposed via a public setter, so we use reflection.
         *
         * @param host the host name or IP address to be used by {@code getInetAddress()}
         */
        public void setRemoteHost(String host) {
            try {
                Field f = AbstractServerSocketAppender.class.getDeclaredField("remoteHost");
                f.setAccessible(true);
                f.set(this, host);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to set remoteHost via reflection", e);
            }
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

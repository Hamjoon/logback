package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SDTest {

    /**
     * Simple concrete implementation of the abstract class so that we can
     * invoke the protected {@code getInetAddress()} method via reflection.
     *
     * The original {@code AbstractServerSocketAppender} declares a few abstract
     * members (e.g. {@code getPST()}) and does not expose a public
     * {@code setRemoteHost(String)} method in the version used for this kata.
     * This concrete subclass therefore:
     * <ul>
     *   <li>implements the missing abstract method(s) with a no‑op stub,</li>
     *   <li>provides a public {@code setRemoteHost(String)} that writes directly
     *       to the (private) {@code remoteHost} field of the superclass via
     *       reflection.</li>
     * </ul>
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the address resolution logic.
        }

        /**
         * The abstract {@code getPST()} method is required by the superclass.
         * For the purpose of this test we simply return {@code null} because the
         * socket is never actually opened.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }

        /**
         * Helper that mimics the missing {@code setRemoteHost(String)} setter.
         * It writes the supplied host name into the private {@code remoteHost}
         * field of {@link AbstractServerSocketAppender}.
         *
         * @param host the host name to be used by {@code getInetAddress()}
         */
        public void setRemoteHost(String host) {
            try {
                java.lang.reflect.Field f = AbstractServerSocketAppender.class
                        .getDeclaredField("remoteHost");
                f.setAccessible(true);
                f.set(this, host);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set remoteHost via reflection", e);
            }
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // 1. When no remoteHost is configured the method should return the
        //    wildcard address (0.0.0.0).
        // -----------------------------------------------------------------
        Method getInetAddress = AbstractServerSocketAppender.class
                .getDeclaredMethod("getInetAddress");
        getInetAddress.setAccessible(true);
        InetAddress addressNoHost = (InetAddress) getInetAddress.invoke(appender);
        assertNotNull("InetAddress must not be null when remoteHost is not set", addressNoHost);
        assertEquals("0.0.0.0", addressNoHost.getHostAddress());

        // -----------------------------------------------------------------
        // 2. When a remoteHost is supplied the method must resolve it.
        // -----------------------------------------------------------------
        String expectedHost = "127.0.0.1";
        appender.setRemoteHost(expectedHost);
        InetAddress addressWithHost = (InetAddress) getInetAddress.invoke(appender);
        assertNotNull("InetAddress must not be null when remoteHost is set", addressWithHost);
        assertEquals(expectedHost, addressWithHost.getHostAddress());

        // -----------------------------------------------------------------
        // 3. Verify that an unknown host results in the expected exception.
        // -----------------------------------------------------------------
        appender.setRemoteHost("non.existent.host.invalid");
        try {
            getInetAddress.invoke(appender);
            fail("Expected UnknownHostException to be thrown for an invalid host");
        } catch (Exception e) {
            // InvocationTargetException wraps the actual cause.
            Throwable cause = e.getCause();
            assertTrue("Cause should be UnknownHostException",
                    cause instanceof UnknownHostException);
        }
    }
}

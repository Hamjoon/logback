package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SDTest {

    /**
     * Simple concrete implementation of the abstract class so that we can
     * invoke the protected {@code getInetAddress()} method via reflection.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the address resolution logic.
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

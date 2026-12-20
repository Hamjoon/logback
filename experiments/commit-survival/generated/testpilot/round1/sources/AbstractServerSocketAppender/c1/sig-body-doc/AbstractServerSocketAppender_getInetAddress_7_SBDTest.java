package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_SBDTest {

    /**
     * Verifies that {@code getInetAddress()} returns {@code null} when no address
     * is configured and returns the correct {@link InetAddress} when an address
     * string is supplied.
     */
    @Test
    public void testGetInetAddress() throws Exception {
        // --------------------------------------------------------------------
        // Helper concrete implementation – AbstractServerSocketAppender is abstract
        // --------------------------------------------------------------------
        class TestAppender extends AbstractServerSocketAppender<Object> {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            protected void startServer() { /* no‑op */ }

            @Override
            protected void stopServer() { /* no‑op */ }

            @Override
            public String getRemoteHost() { return null; }

            @Override
            public int getPort() { return 0; }
        }

        // --------------------------------------------------------------
        // 1. When no address is set, getInetAddress() must return null.
        // --------------------------------------------------------------
        TestAppender appenderNoAddress = new TestAppender();
        Method getInetAddressMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("getInetAddress");
        getInetAddressMethod.setAccessible(true);
        Object resultNoAddress = getInetAddressMethod.invoke(appenderNoAddress);
        assertNull("Expected null when address is not configured", resultNoAddress);

        // --------------------------------------------------------------
        // 2. When an address is set, getInetAddress() must resolve it.
        // --------------------------------------------------------------
        TestAppender appenderWithAddress = new TestAppender();
        // The public setter defined in AbstractServerSocketAppender
        appenderWithAddress.setAddress("127.0.0.1");

        Object resultWithAddress = getInetAddressMethod.invoke(appenderWithAddress);
        assertNotNull("Expected non‑null InetAddress when address is configured", resultWithAddress);
        assertTrue("Result should be an InetAddress", resultWithAddress instanceof InetAddress);

        InetAddress expected = InetAddress.getByName("127.0.0.1");
        assertEquals("InetAddress does not match the configured address",
                expected, resultWithAddress);
    }
}

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.InetAddress;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_SBDTest {

    /**
     * Concrete helper that satisfies all abstract members of
     * {@link AbstractServerSocketAppender}.  The implementation is deliberately
     * minimal because the test only exercises {@code getInetAddress()}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op – not needed for this test
        }

        @Override
        public void stop() {
            // no‑op – not needed for this test
        }

        @Override
        protected void startServer() {
            // no‑op – not needed for this test
        }

        @Override
        protected void stopServer() {
            // no‑op – not needed for this test
        }

        @Override
        public String getRemoteHost() {
            return null; // not used in this test
        }

        @Override
        public int getPort() {
            return 0; // not used in this test
        }

        /**
         * {@link AbstractServerSocketAppender} declares an abstract
         * {@code getPST()} method that returns a {@link ProtocolServer}.
         * For the purpose of this test we can safely return {@code null}.
         */
        @Override
        protected ProtocolServer getPST() {
            return null;
        }
    }

    /**
     * Verifies that {@code getInetAddress()} returns {@code null} when no address
     * is configured and returns the correct {@link InetAddress} when an address
     * string is supplied.
     */
    @Test
    public void testGetInetAddress() throws Exception {
        // --------------------------------------------------------------------
        // 1. When no address is set, getInetAddress() must return null.
        // --------------------------------------------------------------------
        TestAppender appenderNoAddress = new TestAppender();

        Method getInetAddressMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("getInetAddress");
        getInetAddressMethod.setAccessible(true);

        Object resultNoAddress = getInetAddressMethod.invoke(appenderNoAddress);
        assertNull("Expected null when address is not configured", resultNoAddress);

        // --------------------------------------------------------------------
        // 2. When an address is set, getInetAddress() must resolve it.
        // --------------------------------------------------------------------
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

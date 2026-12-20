package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_SDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} used only for testing the
     * {@code setAddress(String)} method. The abstract {@code startServer()} method is
     * implemented as a no‑op because the test does not need any real server socket.
     * The abstract {@code getPST()} method (required by the superclass) is also
     * implemented with a stub that returns {@code null} – it is not used by this test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // not needed for this test
            return null;
        }

        @Override
        public void start() {
            // invoke the parent implementation so that the appender can be started
            super.start();
        }
    }

    @Test
    public void testSetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // ---- test with a valid IPv4 address ---------------------------------
        String validAddress = "127.0.0.1";
        appender.setAddress(validAddress);

        // Use reflection to read the protected fields
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field inetAddressField = AbstractServerSocketAppender.class.getDeclaredField("inetAddress");
        inetAddressField.setAccessible(true);

        String storedAddress = (String) addressField.get(appender);
        InetAddress storedInet = (InetAddress) inetAddressField.get(appender);

        assertEquals("The address field should contain the string passed to setAddress",
                validAddress, storedAddress);
        assertNotNull("inetAddress should be resolved for a valid address", storedInet);
        assertEquals("inetAddress should resolve to the same IP", validAddress, storedInet.getHostAddress());

        // ---- test with a null address ----------------------------------------
        appender.setAddress(null);

        storedAddress = (String) addressField.get(appender);
        storedInet = (InetAddress) inetAddressField.get(appender);

        assertNull("The address field should be null after setting null", storedAddress);
        assertNull("inetAddress should be cleared when address is null", storedInet);
    }
}

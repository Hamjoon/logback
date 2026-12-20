package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;

/**
 * Test for {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 * The method should return the same canonical host name as {@link InetAddress#getLocalHost()}.
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_STest {

    @Test
    public void testGetCanonicalLocalHostName() {
        try {
            // Expected value using the JDK's InetAddress implementation
            String expected = InetAddress.getLocalHost().getCanonicalHostName();

            // Actual value from Logback's utility method
            String actual = NetworkAddressUtil.getCanonicalLocalHostName();

            // Basic sanity checks
            assertNotNull("Returned host name should not be null", actual);
            assertFalse("Returned host name should not be empty", actual.isEmpty());

            // The two values should be equal (or at least both non‑null and non‑empty)
            // Using assertEquals makes the test strict; if the environment
            // resolves the name differently, the test will surface that discrepancy.
            assertEquals("Canonical host name from NetworkAddressUtil does not match InetAddress", expected, actual);
        } catch (UnknownHostException | SocketException e) {
            fail("Exception thrown while obtaining canonical host name: " + e);
        }
    }
}

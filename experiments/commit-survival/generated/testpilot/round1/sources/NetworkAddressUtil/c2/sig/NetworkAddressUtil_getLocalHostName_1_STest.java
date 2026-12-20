package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;

public class NetworkAddressUtil_getLocalHostName_1_STest {

    @Test
    public void testGetLocalHostName() throws UnknownHostException, SocketException {
        // Expected host name as reported by the JDK
        String expected = InetAddress.getLocalHost().getHostName();

        // Actual host name obtained from Logback's utility method
        String actual = NetworkAddressUtil.getLocalHostName();

        // Basic sanity checks
        assertNotNull("Local host name should not be null", actual);
        assertFalse("Local host name should not be empty", actual.isEmpty());

        // Verify that Logback's method returns the same value as the JDK
        assertEquals("Local host name should match InetAddress.getLocalHost().getHostName()", expected, actual);
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;

import java.net.InetAddress;

import static org.junit.Assert.*;

public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_STest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() throws Exception {
        // Exercise the method under test using an instance (the method is non‑static)
        NetworkAddressUtil util = new NetworkAddressUtil();
        String actual = util.safelyGetCanonicalLocalHostName();

        // The method must never return null
        assertNotNull("Result should never be null", actual);
        // The result should be a non‑empty string
        assertFalse("Result should not be empty", actual.isEmpty());

        // Determine the expected value using the same logic that the implementation uses.
        String expected;
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            expected = localHost.getCanonicalHostName();
        } catch (Exception e) {
            // If InetAddress.getLocalHost() fails, the utility falls back to "UNKNOWN_HOST"
            expected = "UNKNOWN_HOST";
        }

        // Verify that the utility method returns the expected value.
        assertEquals(
                "safelyGetCanonicalLocalHostName() returned an unexpected value",
                expected,
                actual);
    }
}

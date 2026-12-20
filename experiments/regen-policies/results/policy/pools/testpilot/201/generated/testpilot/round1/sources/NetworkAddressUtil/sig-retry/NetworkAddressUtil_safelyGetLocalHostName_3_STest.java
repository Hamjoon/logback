package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;

/**
 * Test class for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_STest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Exercise the method under test via an instance (the method is non‑static)
        NetworkAddressUtil util = new NetworkAddressUtil();
        String actual = util.safelyGetLocalHostName();

        // Basic sanity checks – the method must never return null or an empty string
        assertNotNull("safelyGetLocalHostName() must not return null", actual);
        assertFalse("safelyGetLocalHostName() must not return an empty string", actual.isEmpty());

        // Determine the expected value using the same logic that the production code uses.
        // If InetAddress.getLocalHost() works we expect the real host name,
        // otherwise we expect the fallback constant UNKNOWN_HOST.
        try {
            String expected = InetAddress.getLocalHost().getHostName();
            if (expected != null && !expected.isEmpty()) {
                assertEquals("When the local host name can be resolved, the method should return it",
                             expected, actual);
            } else {
                // Defensive: if the host name is somehow null/empty, the util should fall back.
                assertEquals("When the resolved host name is empty, fallback to UNKNOWN_HOST",
                             "UNKNOWN_HOST", actual);
            }
        } catch (Exception e) {
            // Any exception (e.g., UnknownHostException) should cause the util to return UNKNOWN_HOST.
            assertEquals("On exception, the method must return UNKNOWN_HOST",
                         "UNKNOWN_HOST", actual);
        }
    }
}

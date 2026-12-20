package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SDTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Create an instance of NetworkAddressUtil (the method is non‑static)
        NetworkAddressUtil util = new NetworkAddressUtil();

        // Exercise the method under test
        String hostName = util.safelyGetLocalHostName();

        // The method must never return null
        assertNotNull("safelyGetLocalHostName() must not return null", hostName);

        // It should either return the constant "UNKNOWN_HOST" or a non‑empty, non‑blank string.
        boolean isUnknown = "UNKNOWN_HOST".equals(hostName);
        boolean isNonEmpty = hostName != null && !hostName.trim().isEmpty();

        assertTrue(
                "safelyGetLocalHostName() should return UNKNOWN_HOST or a non‑empty host name",
                isUnknown || isNonEmpty
        );
    }
}

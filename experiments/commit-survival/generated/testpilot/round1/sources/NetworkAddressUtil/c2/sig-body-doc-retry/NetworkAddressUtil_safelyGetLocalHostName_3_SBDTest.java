package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SBDTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Create an instance of the class under test (the method is non‑static)
        NetworkAddressUtil addressUtil = new NetworkAddressUtil();

        // Invoke the method under test
        String hostName = addressUtil.safelyGetLocalHostName();

        // The method should never return null
        assertNotNull("Host name must not be null", hostName);

        // It should never return the placeholder for an unknown host
        assertNotEquals("Host name should not be the unknown placeholder",
                CoreConstants.UNKNOWN_LOCALHOST, hostName);

        // The returned name should contain at least one non‑whitespace character
        assertTrue("Host name should contain non‑whitespace characters",
                hostName.trim().length() > 0);
    }
}

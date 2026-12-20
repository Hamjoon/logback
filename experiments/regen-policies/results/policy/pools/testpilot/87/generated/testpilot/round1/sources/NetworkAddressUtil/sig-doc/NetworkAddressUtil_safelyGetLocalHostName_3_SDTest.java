package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SDTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.safelyGetLocalHostName();

        // The method must never return null
        assertNotNull("safelyGetLocalHostName() must not return null", hostName);

        // It should either return the constant UNKNOWN_HOST or a non‑empty, non‑blank string.
        boolean isUnknown = CoreConstants.UNKNOWN_HOST.equals(hostName);
        boolean isNonEmpty = hostName != null && !hostName.trim().isEmpty();

        assertTrue(
                "safelyGetLocalHostName() should return UNKNOWN_HOST or a non‑empty host name",
                isUnknown || isNonEmpty
        );
    }
}

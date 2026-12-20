package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_STest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.safelyGetCanonicalLocalHostName();

        // The method must never return null
        assertNotNull("Host name should never be null", hostName);

        // It should return a non‑empty string
        assertFalse("Host name should not be empty", hostName.isEmpty());

        // It must not fall back to the UNKNOWN_HOST constant
        assertThat("Host name should not be the fallback UNKNOWN_HOST value",
                hostName, not(equalTo(CoreConstants.UNKNOWN_HOST)));

        // The returned value should look like a valid host name (basic sanity check)
        // Accept either a simple name or a fully‑qualified domain name.
        assertThat("Host name should match a simple host name pattern",
                hostName, matchesPattern("^[a-zA-Z0-9_.-]+$"));
    }
}

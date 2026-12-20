package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NetworkAddressUtil_safelyGetLocalHostName_3_STest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Invoke the method under test.
        String host = NetworkAddressUtil.safelyGetLocalHostName();

        // The method must never return null.
        assertNotNull("Host name should not be null", host);

        // It should never be an empty string.
        assertThat("Host name should not be empty", host,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // Acceptable values are either the unknown‑host constant or a plausible hostname.
        if (!CoreConstants.UNKNOWN_HOST.equals(host)) {
            // Simple sanity check: hostname consists of letters, digits, hyphens and dots.
            assertThat("Host name should match a simple hostname pattern",
                    host, Matchers.matchesPattern("^[A-Za-z0-9.-]+$"));
        }
    }
}

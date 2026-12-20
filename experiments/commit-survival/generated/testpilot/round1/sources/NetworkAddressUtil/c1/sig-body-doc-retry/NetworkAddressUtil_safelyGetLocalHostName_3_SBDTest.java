package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SBDTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Create an instance of NetworkAddressUtil to call the non‑static method
        NetworkAddressUtil util = new NetworkAddressUtil();

        // Exercise the method under test
        String hostname = util.safelyGetLocalHostName();

        // Verify that a non‑null, non‑empty value is returned
        assertNotNull("Hostname should not be null", hostname);
        assertThat("Hostname should not be the placeholder for unknown hosts",
                hostname, Matchers.not(CoreConstants.UNKNOWN_LOCALHOST));
        assertThat("Hostname should contain at least one non‑whitespace character",
                hostname.trim().length(), Matchers.greaterThan(0));
    }
}

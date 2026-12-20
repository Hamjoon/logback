package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_SDTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Create an instance because the method is non‑static
        NetworkAddressUtil addressUtil = new NetworkAddressUtil();

        // Exercise the method under test
        String hostName = addressUtil.safelyGetLocalHostName();

        // The method must never return null
        assertNotNull("Host name should never be null", hostName);

        // The returned string should contain at least one non‑whitespace character
        assertFalse("Host name should not be empty or whitespace only",
                hostName.trim().isEmpty());

        // In a normal environment the fallback value UNKNOWN_HOST must not be returned.
        // Use the literal "UNKNOWN_HOST" to avoid a missing constant in some CoreConstants versions.
        assertThat("Host name should not be the fallback value",
                hostName, Matchers.not("UNKNOWN_HOST"));
    }
}

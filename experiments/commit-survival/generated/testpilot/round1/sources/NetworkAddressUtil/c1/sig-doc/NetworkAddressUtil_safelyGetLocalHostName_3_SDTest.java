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
        // Exercise the method under test
        String hostName = NetworkAddressUtil.safelyGetLocalHostName();

        // The method must never return null
        assertNotNull("Host name should never be null", hostName);

        // The returned string should contain at least one non‑whitespace character
        assertFalse("Host name should not be empty or whitespace only",
                hostName.trim().isEmpty());

        // In a normal environment the fallback value UNKNOWN_HOST must not be returned
        // If it is returned, the environment cannot resolve the local host name,
        // which is a legitimate fallback but should be visible in the test output.
        assertThat("Host name should not be the fallback value",
                hostName, Matchers.not(CoreConstants.UNKNOWN_HOST));
    }
}

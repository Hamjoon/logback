package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NetworkAddressUtil#getLocalHostName()}.
 */
public class NetworkAddressUtil_getLocalHostName_1_SBTest {

    @Test
    public void testGetLocalHostName() throws Exception {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.getLocalHostName();

        // Verify that a host name is returned and it is a non‑empty string
        assertNotNull("Host name should not be null", hostName);
        assertThat("Host name should not be empty", hostName,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // Very basic sanity check: a host name normally does not contain whitespace
        assertThat("Host name should not contain whitespace", hostName,
                Matchers.matchesPattern("^[^\\s]+$"));
    }
}

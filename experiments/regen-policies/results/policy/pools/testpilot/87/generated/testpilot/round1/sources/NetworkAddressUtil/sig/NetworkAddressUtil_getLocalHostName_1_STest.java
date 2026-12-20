package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.UnknownHostException;
import java.net.SocketException;

/**
 * Tests for {@link NetworkAddressUtil#getLocalHostName()}.
 */
public class NetworkAddressUtil_getLocalHostName_1_STest {

    @Test
    public void testGetLocalHostName() throws UnknownHostException, SocketException {
        // Exercise the method under test
        String hostname = NetworkAddressUtil.getLocalHostName();

        // Verify that a non‑null, non‑empty hostname is returned
        assertNotNull("Hostname should not be null", hostname);
        assertThat("Hostname should not be empty or null", hostname,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // Basic sanity check: hostnames consist of letters, digits, hyphens, dots and underscores
        assertThat("Hostname contains illegal characters", hostname,
                Matchers.matchesPattern("^[\\w.-]+$"));
    }
}

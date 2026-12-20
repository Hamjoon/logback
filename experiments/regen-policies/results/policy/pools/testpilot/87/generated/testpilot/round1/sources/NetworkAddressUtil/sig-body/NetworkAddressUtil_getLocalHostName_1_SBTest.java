package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link NetworkAddressUtil#getLocalHostName()}.
 */
public class NetworkAddressUtil_getLocalHostName_1_SBTest {

    @Test
    public void testGetLocalHostName() throws Exception {
        // Exercise the method under test.
        String actualHostName = NetworkAddressUtil.getLocalHostName();

        // The method must never return null or an empty string.
        assertNotNull("Hostname should not be null", actualHostName);
        assertThat("Hostname should not be empty", actualHostName,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // When the underlying InetAddress call succeeds, the returned value
        // should match the system's host name. If it fails (throws
        // UnknownHostException), the fallback implementation still returns a
        // non‑empty string, which we have already asserted above.
        try {
            String expectedHostName = InetAddress.getLocalHost().getHostName();
            assertEquals("Hostname should match InetAddress.getLocalHost()", expectedHostName, actualHostName);
        } catch (UnknownHostException ignored) {
            // Expected in environments where the host name cannot be resolved.
            // The earlier non‑null / non‑empty assertions are sufficient.
        }
    }
}

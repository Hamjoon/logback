package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 *
 * The method should never return {@code null} or an empty string.
 * It either returns the canonical host name obtained from {@link java.net.InetAddress#getLocalHost()}
 * or, if that fails, a fallback string produced by {@code getLocalAddressAsString()}.
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_SBTest {

    @Test
    public void testGetCanonicalLocalHostName() {
        try {
            String hostName = NetworkAddressUtil.getCanonicalLocalHostName();

            // The method must never return null.
            assertNotNull("Canonical host name should not be null", hostName);

            // The method must never return an empty string.
            assertThat("Canonical host name should not be empty",
                    hostName, Matchers.not(Matchers.isEmptyOrNullString()));

            // The result should look like a host name – at least one character and
            // optionally contain a dot (e.g., "localhost" or "myhost.example.com").
            // We use a simple regex to avoid being too strict across environments.
            assertTrue("Canonical host name should match a simple host pattern",
                    hostName.matches("^[a-zA-Z0-9._-]+$"));
        } catch (Exception e) {
            fail("getCanonicalLocalHostName() threw an unexpected exception: " + e);
        }
    }
}

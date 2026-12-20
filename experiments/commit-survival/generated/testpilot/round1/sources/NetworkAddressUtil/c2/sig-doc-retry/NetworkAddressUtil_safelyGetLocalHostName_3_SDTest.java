package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;

/**
 * Tests {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_SDTest {

    @Test
    public void testSafelyGetLocalHostName() throws Exception {
        // Obtain the host name the JDK would return under normal circumstances.
        String expectedHostName = InetAddress.getLocalHost().getHostName();

        // Call the method under test.
        NetworkAddressUtil util = new NetworkAddressUtil();
        String actualHostName = util.safelyGetLocalHostName();

        // The method must never return {@code null} or an empty string.
        assertNotNull("Result should not be null", actualHostName);
        assertThat("Result should not be empty", actualHostName,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // If the JDK could resolve a host name, the utility should return the same value.
        // Otherwise (e.g., on a mis‑configured CI node) it should fall back to UNKNOWN_HOST.
        if (!NetworkAddressUtil.UNKNOWN_HOST.equals(expectedHostName)) {
            assertEquals("The safely obtained host name should match InetAddress.getLocalHost()",
                    expectedHostName, actualHostName);
        } else {
            assertEquals("When InetAddress fails, the fallback should be UNKNOWN_HOST",
                    NetworkAddressUtil.UNKNOWN_HOST, actualHostName);
        }
    }
}

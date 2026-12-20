package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;

/**
 * Tests for {@link NetworkAddressUtil#getLocalHostName()}.
 * The method should return a non‑null, non‑empty host name.
 * In normal environments it matches {@code InetAddress.getLocalHost().getHostName()},
 * otherwise it may fall back to a dotted‑decimal IP address.
 */
public class NetworkAddressUtil_getLocalHostName_1_SBTest {

    @Test
    public void testGetLocalHostName() throws Exception {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.getLocalHostName();

        // Basic sanity checks
        assertNotNull("Host name must not be null", hostName);
        assertFalse("Host name must not be empty", hostName.isEmpty());

        // Expected value when the system can resolve its own host name
        String expected = InetAddress.getLocalHost().getHostName();

        // The result should either be the resolved host name or, if resolution failed,
        // a fallback IP address in dotted‑decimal form.
        assertThat("Host name should be the resolved name or a fallback IP address",
                hostName,
                Matchers.anyOf(
                        Matchers.equalTo(expected),
                        Matchers.matchesPattern("\\d+\\.\\d+\\.\\d+\\.\\d+")
                ));
    }
}

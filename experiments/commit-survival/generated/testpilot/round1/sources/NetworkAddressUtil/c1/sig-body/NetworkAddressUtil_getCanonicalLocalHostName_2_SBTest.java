package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NetworkAddressUtil_getCanonicalLocalHostName_2_SBTest {

    @Test
    public void testGetCanonicalLocalHostName() throws Exception {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.getCanonicalLocalHostName();

        // Verify that a non‑null, non‑empty string is returned
        assertNotNull("Canonical host name should not be null", hostName);
        assertFalse("Canonical host name should not be empty", hostName.isEmpty());

        // The result should either be a fully qualified domain name (contains a dot)
        // or the simple fallback value "localhost"
        assertThat("Canonical host name should be a FQDN or 'localhost'",
                hostName,
                Matchers.anyOf(
                        Matchers.containsString("."),
                        Matchers.equalTo("localhost")
                ));
    }
}

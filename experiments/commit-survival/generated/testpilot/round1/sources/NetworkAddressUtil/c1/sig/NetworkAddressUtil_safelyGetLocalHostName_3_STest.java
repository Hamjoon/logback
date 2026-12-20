package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 *
 * The method should either return a non‑empty host name obtained from
 * {@code InetAddress.getLocalHost().getHostName()} or, if any exception is
 * thrown while obtaining the host name, fall back to {@link CoreConstants#UNKNOWN_HOST}.
 *
 * This test asserts that the returned value satisfies one of those two
 * expectations.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_STest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.safelyGetLocalHostName();

        // The method must never return null
        assertNotNull("Host name must not be null", hostName);

        // It must either be the fallback constant or a plausible host name.
        // A simple host‑name pattern: letters, digits, hyphens and dots.
        assertThat("Host name should be either UNKNOWN_HOST or a valid hostname",
                hostName,
                Matchers.anyOf(
                        Matchers.equalTo(CoreConstants.UNKNOWN_HOST),
                        Matchers.matchesPattern("^[a-zA-Z0-9.-]+$")
                ));
    }
}

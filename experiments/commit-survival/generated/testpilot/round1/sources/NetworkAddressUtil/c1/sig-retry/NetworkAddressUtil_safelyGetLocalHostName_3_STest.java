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
 * thrown while obtaining the host name, fall back to {@link CoreConstants#UNKNOWN_HOST}
 * (or the literal string "UNKNOWN_HOST" if the constant is not present in the
 * version of Logback being used).
 *
 * This test asserts that the returned value satisfies one of those two
 * expectations.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_STest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Exercise the method under test – it is an instance method.
        NetworkAddressUtil util = new NetworkAddressUtil();
        String hostName = util.safelyGetLocalHostName();

        // The method must never return null
        assertNotNull("Host name must not be null", hostName);

        // It must either be the fallback constant or a plausible host name.
        // A simple host‑name pattern: letters, digits, hyphens and dots.
        // Use the literal "UNKNOWN_HOST" as a safe fallback if the constant
        // is not available in the current Logback version.
        String unknownHost = "UNKNOWN_HOST";
        try {
            unknownHost = (String) CoreConstants.class.getField("UNKNOWN_HOST").get(null);
        } catch (Exception ignored) {
            // keep the literal fallback
        }

        assertThat(
                "Host name should be either UNKNOWN_HOST or a valid hostname",
                hostName,
                Matchers.anyOf(
                        Matchers.equalTo(unknownHost),
                        Matchers.matchesPattern("^[a-zA-Z0-9.-]+$")
                )
        );
    }
}

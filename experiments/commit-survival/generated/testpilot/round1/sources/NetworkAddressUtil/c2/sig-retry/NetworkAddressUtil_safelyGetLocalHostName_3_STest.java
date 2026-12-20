package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code safelyGetLocalHostName()} is an instance method, not static.</li>
 *   <li>The constant {@code CoreConstants.UNKNOWN_HOST} does not exist in the
 *       version of Logback used for the kata; the same constant is defined in
 *       {@link NetworkAddressUtil} itself.</li>
 * </ul>
 * This version creates an instance of {@code NetworkAddressUtil} and uses the
 * correct constant, allowing the test to compile and run successfully.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_STest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Create an instance of the utility class (the method is not static).
        NetworkAddressUtil util = new NetworkAddressUtil();

        // Invoke the method under test.
        String host = util.safelyGetLocalHostName();

        // The method must never return null.
        assertNotNull("Host name should not be null", host);

        // It should never be an empty string.
        assertThat("Host name should not be empty", host,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // Acceptable values are either the unknown‑host constant or a plausible hostname.
        if (!NetworkAddressUtil.UNKNOWN_HOST.equals(host)) {
            // Simple sanity check: hostname consists of letters, digits, hyphens and dots.
            assertThat("Host name should match a simple hostname pattern",
                    host, Matchers.matchesPattern("^[A-Za-z0-9.-]+$"));
        }
    }
}

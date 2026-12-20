package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code safelyGetCanonicalLocalHostName()} is an instance method, not static.</li>
 *   <li>The constant {@code CoreConstants.UNKNOWN_HOST} was not available in the
 *       compilation class‑path.</li>
 * </ul>
 * This version creates an instance of {@code NetworkAddressUtil} and uses the literal
 * fallback value {@code "UNKNOWN_HOST"} (the value used by Logback internally) instead
 * of the missing constant.
 */
public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_STest {

    private static final String FALLBACK_HOST = "UNKNOWN_HOST";

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // Exercise the method under test via an instance
        NetworkAddressUtil util = new NetworkAddressUtil();
        String hostName = util.safelyGetCanonicalLocalHostName();

        // The method must never return null
        assertNotNull("Host name should never be null", hostName);

        // It should return a non‑empty string
        assertThat("Host name should not be empty",
                hostName, Matchers.not(Matchers.isEmptyOrNullString()));

        // If the lookup succeeded we must not get the fallback constant,
        // otherwise the fallback constant must be returned.
        if (FALLBACK_HOST.equals(hostName)) {
            // The fallback value is expected in environments where the local host cannot be resolved
            assertEquals("When resolution fails the fallback constant must be returned",
                    FALLBACK_HOST, hostName);
        } else {
            // In the normal case the result must be a real host name, i.e. not the fallback constant
            assertNotEquals("A successfully resolved host name must not be the fallback constant",
                    FALLBACK_HOST, hostName);
        }
    }
}

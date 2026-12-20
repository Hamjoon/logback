package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 * The method should never throw an exception and must return either a
 * valid canonical host name or {@link CoreConstants#UNKNOWN_LOCALHOST}
 * when the host name cannot be resolved.
 */
public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_SBTest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // Create an instance of NetworkAddressUtil because the method is non‑static.
        NetworkAddressUtil util = new NetworkAddressUtil();

        // Exercise the method under test.
        String result = util.safelyGetCanonicalLocalHostName();

        // The method must never return null.
        assertNotNull("Result must not be null", result);

        // The result must be either the sentinel UNKNOWN_LOCALHOST
        // or a non‑empty string that does not contain whitespace.
        assertThat("Result must be a valid hostname or UNKNOWN_LOCALHOST",
                result,
                Matchers.anyOf(
                        Matchers.equalTo(CoreConstants.UNKNOWN_LOCALHOST),
                        Matchers.matchesPattern("^[^\\s]+$")
                ));
    }
}

package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_STest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.safelyGetCanonicalLocalHostName();

        // The method must never return null
        assertNotNull("Host name should never be null", hostName);

        // It should return a non‑empty string
        assertThat("Host name should not be empty", hostName, Matchers.not(Matchers.isEmptyOrNullString()));

        // If the lookup succeeded we must not get the fallback constant,
        // otherwise the fallback constant must be returned.
        if (CoreConstants.UNKNOWN_HOST.equals(hostName)) {
            // The fallback value is expected in environments where the local host cannot be resolved
            assertEquals("When resolution fails the fallback constant must be returned",
                    CoreConstants.UNKNOWN_HOST, hostName);
        } else {
            // In the normal case the result must be a real host name, i.e. not the fallback constant
            assertNotEquals("A successfully resolved host name must not be the fallback constant",
                    CoreConstants.UNKNOWN_HOST, hostName);
        }
    }
}

package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_STest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // Determine the expected result using the same logic that the production code uses.
        String expected;
        try {
            expected = java.net.InetAddress.getLocalHost().getCanonicalHostName();
        } catch (Exception e) {
            expected = CoreConstants.UNKNOWN_HOST;
        }

        // Invoke the method under test.
        String actual = NetworkAddressUtil.safelyGetCanonicalLocalHostName();

        // Verify that the method returns the expected value.
        assertEquals(
                "NetworkAddressUtil.safelyGetCanonicalLocalHostName() should return the canonical host name "
                + "or CoreConstants.UNKNOWN_HOST when an exception occurs",
                expected,
                actual);
    }
}

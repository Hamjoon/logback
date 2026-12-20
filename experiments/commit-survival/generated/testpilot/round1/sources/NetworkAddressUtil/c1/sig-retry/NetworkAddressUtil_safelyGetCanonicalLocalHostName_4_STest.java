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
            // Fallback to the literal used by CoreConstants when the constant is unavailable.
            expected = "UNKNOWN_HOST";
        }

        // Invoke the method under test.
        NetworkAddressUtil util = new NetworkAddressUtil();
        String actual = util.safelyGetCanonicalLocalHostName();

        // Verify that the method returns the expected value.
        assertEquals(
                "NetworkAddressUtil.safelyGetCanonicalLocalHostName() should return the canonical host name "
                + "or \"UNKNOWN_HOST\" when an exception occurs",
                expected,
                actual);
    }
}

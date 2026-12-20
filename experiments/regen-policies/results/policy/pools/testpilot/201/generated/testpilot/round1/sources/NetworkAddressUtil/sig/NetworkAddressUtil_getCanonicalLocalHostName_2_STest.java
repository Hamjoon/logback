package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 * The method is expected to return a non‑null, non‑empty canonical host name.
 * In most environments this will be identical to {@code InetAddress.getLocalHost()
 * .getCanonicalHostName()}, but the test tolerates environments where the
 * latter throws {@link UnknownHostException}.
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_STest {

    @Test
    public void testGetCanonicalLocalHostName() throws Exception {
        // Exercise the method under test
        String canonicalName = NetworkAddressUtil.getCanonicalLocalHostName();

        // Basic sanity checks
        assertNotNull("Canonical host name must not be null", canonicalName);
        assertFalse("Canonical host name must not be empty or whitespace only",
                canonicalName.trim().isEmpty());

        // The name should not contain whitespace characters (a simple validity check)
        assertThat("Canonical host name should not contain whitespace",
                canonicalName, Matchers.matchesPattern("^[^\\s]+$"));

        // Verify that, when possible, the result matches the JDK's view of the canonical host name.
        try {
            String jdkCanonical = InetAddress.getLocalHost().getCanonicalHostName();
            assertEquals("Method should return the same canonical host name as InetAddress",
                    jdkCanonical, canonicalName);
        } catch (UnknownHostException e) {
            // In some CI environments the local host may be unknown.
            // The earlier assertions already guarantee a reasonable result.
        }
    }
}

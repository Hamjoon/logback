package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;

/**
 * Test for {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_STest {

    @Test
    public void testGetCanonicalLocalHostName() throws Exception {
        // Exercise the method under test
        String actual = NetworkAddressUtil.getCanonicalLocalHostName();

        // Basic sanity checks
        assertNotNull("Canonical host name should not be null", actual);
        assertThat("Canonical host name should not be empty", actual, Matchers.not(Matchers.isEmptyOrNullString()));

        // Verify that it matches the JVM's view of the local host name
        String expected = InetAddress.getLocalHost().getCanonicalHostName();
        assertEquals("Canonical host name should match InetAddress.getLocalHost()", expected, actual);
    }
}

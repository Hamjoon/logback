package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Tests for {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_SBTest {

    @Test
    public void testGetCanonicalLocalHostName() throws Exception {
        // Arrange: obtain the expected canonical host name using the JDK directly.
        String expected = InetAddress.getLocalHost().getCanonicalHostName();

        // Act: invoke the method under test.
        String actual = NetworkAddressUtil.getCanonicalLocalHostName();

        // Assert: the method should return the same canonical host name.
        assertNotNull("Returned host name should not be null", actual);
        assertEquals("Returned host name should match the JDK's canonical host name", expected, actual);
    }
}

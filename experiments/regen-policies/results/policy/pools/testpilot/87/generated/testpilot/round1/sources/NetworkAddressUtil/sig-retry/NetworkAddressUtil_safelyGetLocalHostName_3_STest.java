package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_STest {

    @Test
    public void testSafelyGetLocalHostName() {
        // 1. Normal execution – should return a non‑null host name.
        NetworkAddressUtil util = new NetworkAddressUtil();
        String normalHost = util.safelyGetLocalHostName();
        assertNotNull("Host name should not be null under normal conditions", normalHost);

        // 2. Simulate a failure in InetAddress.getLocalHost() and verify the fallback.
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            mockedInet.when(InetAddress::getLocalHost)
                      .thenThrow(new UnknownHostException("simulated failure"));

            String fallbackHost = util.safelyGetLocalHostName();
            // The constant name differs between Logback versions; use the one that exists.
            assertEquals("When InetAddress throws, method should return UNKNOWN_HOST",
                         CoreConstants.UNKNOWN_HOST_NAME, fallbackHost);
        }
    }
}

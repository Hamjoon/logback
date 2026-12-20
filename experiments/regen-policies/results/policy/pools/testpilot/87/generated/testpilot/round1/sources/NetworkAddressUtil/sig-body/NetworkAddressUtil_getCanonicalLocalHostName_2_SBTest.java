package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;

/**
 * Tests for {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 * The test covers both the normal path (InetAddress returns a canonical host name)
 * and the fallback path (InetAddress throws {@link UnknownHostException}).
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_SBTest {

    @Test
    public void testGetCanonicalLocalHostName() throws Exception {
        // --------------------------------------------------------------------
        // 1) Normal path – InetAddress.getLocalHost() returns a mock with a
        //    known canonical host name.
        // --------------------------------------------------------------------
        InetAddress mockInetAddress = Mockito.mock(InetAddress.class);
        Mockito.when(mockInetAddress.getCanonicalHostName()).thenReturn("myhost.example.com");

        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockInetAddress);

            String result = NetworkAddressUtil.getCanonicalLocalHostName();
            assertEquals("myhost.example.com", result);
        }

        // --------------------------------------------------------------------
        // 2) Fallback path – InetAddress.getLocalHost() throws UnknownHostException.
        //    The method should fall back to getLocalAddressAsString().
        // --------------------------------------------------------------------
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced failure"));

            // Obtain the expected fallback value via reflection (the helper is private).
            Method fallbackMethod = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
            fallbackMethod.setAccessible(true);
            String expectedFallback = (String) fallbackMethod.invoke(null);

            String result = NetworkAddressUtil.getCanonicalLocalHostName();
            assertEquals(expectedFallback, result);
        }
    }
}

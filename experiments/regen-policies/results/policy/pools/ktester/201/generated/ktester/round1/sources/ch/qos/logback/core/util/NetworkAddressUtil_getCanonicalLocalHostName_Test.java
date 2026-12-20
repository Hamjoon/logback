package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.*;
import java.util.Collections;
import java.util.Enumeration;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getCanonicalLocalHostName_Test {

    /**
     * Helper to create a mocked {@link InetAddress} that returns the given
     * string from {@link InetAddress#getHostAddress()}.
     */
    private static InetAddress mockInetAddress(String hostAddress) throws UnknownHostException {
        InetAddress mock = mock(InetAddress.class);
        when(mock.getHostAddress()).thenReturn(hostAddress);
        // Some implementations also call toString() internally; keep it simple.
        when(mock.toString()).thenReturn(hostAddress);
        return mock;
    }

    /**
     * Convenience wrapper to create an {@link Enumeration} from a collection.
     */
    private static <T> Enumeration<T> enumeration(Iterable<T> iterable) {
        if (iterable instanceof java.util.Collection) {
            return Collections.enumeration((java.util.Collection<T>) iterable);
        } else {
            ArrayList<T> list = new ArrayList<>();
            iterable.forEach(list::add);
            return Collections.enumeration(list);
        }
    }

    /**
     * Helper to create a real {@link InetAddress} for the given textual IP.
     * This avoids mocking final methods such as {@code InetAddress#getHostAddress()}.
     */
    private static InetAddress realInetAddress(String hostAddress) throws UnknownHostException {
        return InetAddress.getByName(hostAddress);
    }

    /**
     * Verify that when {@link InetAddress#getLocalHost()} succeeds,
     * the canonical host name returned by that address is propagated
     * by {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
     */
    @Test
    void testGetCanonicalLocalHostName_ReturnsCanonicalHostName() throws UnknownHostException, SocketException {
        // given
        InetAddress mockInet = mock(InetAddress.class);
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockInet);
            when(mockInet.getCanonicalHostName()).thenReturn("myhost.example.com");
            // when
            String result = NetworkAddressUtil.getCanonicalLocalHostName();
            // then
            assertEquals("myhost.example.com", result);
        }
    }

    /**
     * Verify that when {@link InetAddress#getLocalHost()} throws an
     * {@link UnknownHostException}, the method under test does not
     * propagate the exception but returns a non‑null fallback value.
     * The exact fallback value is implementation‑dependent (it comes
     * from a private helper), so we only assert that a value is returned.
     */
    @Test
    void testGetCanonicalLocalHostName_FallbackOnUnknownHostException() throws Exception {
        // given
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated"));
            // when
            String result = NetworkAddressUtil.getCanonicalLocalHostName();
            // then
            assertNotNull(result, "Fallback host name should not be null");
        }
    }

    /**
     * Fallback flow – {@link InetAddress#getLocalHost()} throws
     * {@link UnknownHostException} and the private helper discovers a
     * non‑loopback address. We mock the network‑interface enumeration so
     * that the helper returns the deterministic address {@code 192.168.1.5}.
     */
    @Test
    void testGetCanonicalLocalHostName_FallbackReturnsSpecificAddress() throws UnknownHostException, SocketException {
        // Prepare a real InetAddress *before* we start mocking static methods of InetAddress.
        InetAddress realAddress = realInetAddress("192.168.1.5");
        // given: force the primary call to fail
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netIfMock = mockStatic(NetworkInterface.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated"));
            // Mock a single network interface that is up, not loopback and has one IPv4 address
            NetworkInterface mockNetIf = mock(NetworkInterface.class);
            when(mockNetIf.isUp()).thenReturn(true);
            when(mockNetIf.isLoopback()).thenReturn(false);
            when(mockNetIf.isVirtual()).thenReturn(false);
            when(mockNetIf.getInetAddresses()).thenReturn(enumeration(Collections.singleton(realAddress)));
            // NetworkInterface.getNetworkInterfaces() returns an enumeration containing our mock
            netIfMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumeration(Collections.singleton(mockNetIf)));
            // when
            String result = NetworkAddressUtil.getCanonicalLocalHostName();
            // then
            assertEquals("192.168.1.5", result);
        }
    }

    /**
     * Fallback flow – the helper cannot find any suitable address and
     * throws {@link UnknownHostException}. The exception must be propagated
     * unchanged by {@code getCanonicalLocalHostName()}.
     */
    @Test
    void testGetCanonicalLocalHostName_FallbackThrowsUnknownHostException() throws UnknownHostException, SocketException {
        // given
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netIfMock = mockStatic(NetworkInterface.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated"));
            // Return an empty enumeration → helper will not find an address and will throw UnknownHostException
            netIfMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(enumeration(Collections.emptyList()));
            // when / then
            assertThrows(UnknownHostException.class, NetworkAddressUtil::getCanonicalLocalHostName, "Expected UnknownHostException to be propagated from fallback");
        }
    }

    /**
     * Fallback flow – {@link NetworkInterface#getNetworkInterfaces()} throws
     * {@link SocketException}. The exception must be propagated unchanged.
     */
    @Test
    void testGetCanonicalLocalHostName_FallbackThrowsSocketException() throws UnknownHostException, SocketException {
        // given
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netIfMock = mockStatic(NetworkInterface.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated"));
            // Simulate a low‑level networking error
            netIfMock.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SocketException("simulated socket error"));
            // when / then
            assertThrows(SocketException.class, NetworkAddressUtil::getCanonicalLocalHostName, "Expected SocketException to be propagated from fallback");
        }
    }
}

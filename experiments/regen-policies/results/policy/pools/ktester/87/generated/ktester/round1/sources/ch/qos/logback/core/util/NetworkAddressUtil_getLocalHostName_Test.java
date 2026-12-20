package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import java.net.*;
import java.util.Collections;
import java.util.Enumeration;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getLocalHostName_Test {

    /**
     * Verifies that {@link NetworkAddressUtil#getLocalHostName()} returns the host name
     * provided by {@link InetAddress#getHostName()} when {@link InetAddress#getLocalHost()}
     * succeeds.
     */
    @Test
    void getLocalHostName_returnsHostNameFromInetAddress() throws UnknownHostException, SocketException {
        // Arrange – mock the static call InetAddress.getLocalHost()
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn("my-host");
            // Act
            String result = NetworkAddressUtil.getLocalHostName();
            // Assert
            assertEquals("my-host", result);
        }
    }

    /**
     * Verifies that when {@link InetAddress#getLocalHost()} throws an {@link UnknownHostException},
     * the method falls back to the internal {@code getLocalAddressAsString()} implementation.
     * <p>
     * The fallback logic is exercised indirectly – we only assert that no exception is
     * propagated and that a non‑null string is returned. The exact content depends on the
     * private implementation, which is intentionally not accessed.
     * </p>
     */
    @Test
    void getLocalHostName_fallbackWhenUnknownHostException() throws UnknownHostException, SocketException {
        // Arrange – force InetAddress.getLocalHost() to throw
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // Act
            String result = NetworkAddressUtil.getLocalHostName();
            // Assert – fallback should produce a non‑null, non‑empty string
            assertNotNull(result, "Fallback host name should not be null");
            assertFalse(result.isEmpty(), "Fallback host name should not be empty");
        }
    }

    @Test
    void getLocalHostName_whenHostNameIsNull_returnsNull() throws UnknownHostException, SocketException {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn(null);
            String result = NetworkAddressUtil.getLocalHostName();
            assertNull(result, "Expected null when InetAddress#getHostName() returns null");
        }
    }

    @Test
    void getLocalHostName_whenHostNameIsEmpty_returnsEmptyString() throws UnknownHostException, SocketException {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn("");
            String result = NetworkAddressUtil.getLocalHostName();
            assertEquals("", result, "Expected empty string when InetAddress#getHostName() returns empty");
        }
    }

    @Test
    void getLocalHostName_whenInetAddressGetLocalHostThrowsSecurityException_propagates() throws UnknownHostException, SocketException {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, NetworkAddressUtil::getLocalHostName, "SecurityException should propagate unchanged");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    @Test
    void getLocalHostName_whenInetAddressGetHostNameThrowsSecurityException_propagates() throws UnknownHostException, SocketException {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenThrow(new SecurityException("host name not allowed"));
            SecurityException thrown = assertThrows(SecurityException.class, NetworkAddressUtil::getLocalHostName, "SecurityException from getHostName() should propagate");
            assertEquals("host name not allowed", thrown.getMessage());
        }
    }

    @Test
    void getLocalHostName_whenInetAddressGetLocalHostReturnsNull_throwsNullPointerException() throws UnknownHostException, SocketException {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenReturn(null);
            assertThrows(NullPointerException.class, NetworkAddressUtil::getLocalHostName, "Calling getHostName() on a null InetAddress should throw NPE");
        }
    }

    /**
     * When {@link InetAddress#getLocalHost()} throws {@link UnknownHostException},
     * {@code getLocalHostName()} falls back to the private method
     * {@code getLocalAddressAsString()}.  The test obtains the expected fallback
     * value via reflection and asserts that the public method returns exactly
     * the same string.
     */
    @Test
    void getLocalHostName_fallbackReturnsValueFromPrivateMethod() throws Exception {
        // Obtain the private fallback method via reflection
        Method fallback = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        fallback.setAccessible(true);
        String expectedFallback = (String) fallback.invoke(null);
        // Force the primary path to fail with UnknownHostException
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            String result = NetworkAddressUtil.getLocalHostName();
            assertEquals(expectedFallback, result, "When primary lookup fails, the fallback string should be returned");
        }
    }

    /**
     * Verifies that if the private fallback method throws {@link UnknownHostException},
     * the exception propagates out of {@code getLocalHostName()}.
     *
     * <p>We achieve this by mocking the static call {@link NetworkInterface#getNetworkInterfaces()}
     * to throw an {@link UnknownHostException} which is caught inside the fallback
     * implementation and re‑thrown.</p>
     */
    @Test
    void getLocalHostName_fallbackThrowsUnknownHostException_propagates() throws Exception {
        // Mock InetAddress#getLocalHost() to trigger fallback
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netMock = mockStatic(NetworkInterface.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // Force the fallback to throw UnknownHostException
            netMock.when(NetworkInterface::getNetworkInterfaces).thenThrow(new UnknownHostException());
            assertThrows(UnknownHostException.class, NetworkAddressUtil::getLocalHostName, "UnknownHostException from fallback should propagate");
        }
    }

    /**
     * Verifies that if the private fallback method throws {@link SocketException},
     * the exception propagates out of {@code getLocalHostName()}.
     */
    @Test
    void getLocalHostName_fallbackThrowsSocketException_propagates() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netMock = mockStatic(NetworkInterface.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // Force the fallback to throw SocketException
            netMock.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SocketException("socket error"));
            assertThrows(SocketException.class, NetworkAddressUtil::getLocalHostName, "SocketException from fallback should propagate");
        }
    }

    /**
     * When the fallback method throws an unexpected {@link RuntimeException},
     * the exception must not be swallowed.
     */
    @Test
    void getLocalHostName_fallbackThrowsRuntimeException_propagates() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netMock = mockStatic(NetworkInterface.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            netMock.when(NetworkInterface::getNetworkInterfaces).thenThrow(new RuntimeException("unexpected"));
            assertThrows(RuntimeException.class, NetworkAddressUtil::getLocalHostName, "RuntimeException from fallback should propagate");
        }
    }
}

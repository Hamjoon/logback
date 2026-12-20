package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getLocalHostName_Test {

    private static Stream<Arguments> successCases() {
        return Stream.of(Arguments.of("my-hostname", "my-hostname", "normal host name"), Arguments.of("", "", "empty host name"), Arguments.of(null, null, "null host name"));
    }

    /**
     * Verifies that when {@link InetAddress#getLocalHost()} returns a valid
     * {@link InetAddress} whose {@code getHostName()} yields a non‑null value,
     * {@code NetworkAddressUtil.getLocalHostName()} returns that host name.
     */
    @Test
    void getLocalHostName_returnsHostNameFromInetAddress() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn("my-hostname");
            String result = NetworkAddressUtil.getLocalHostName();
            assertEquals("my-hostname", result);
        }
    }

    /**
     * Verifies the fallback behaviour: when {@link InetAddress#getLocalHost()}
     * throws an {@link UnknownHostException}, the method should still return a
     * non‑null, non‑empty string (the value produced by the private
     * {@code getLocalAddressAsString()} method). We do not mock the private
     * method; we only assert that the contract is honoured.
     */
    @Test
    void getLocalHostName_fallbackWhenUnknownHostException() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            String result = NetworkAddressUtil.getLocalHostName();
            assertNotNull(result, "Fallback must not return null");
            assertFalse(result.isEmpty(), "Fallback must not return an empty string");
        }
    }

    @Test
    void getLocalHostName_returnsEmptyStringWhenInetAddressIsEmpty() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn("");
            String result = NetworkAddressUtil.getLocalHostName();
            assertEquals("", result, "Empty host name should be returned unchanged");
        }
    }

    @Test
    void getLocalHostName_returnsNullWhenInetAddressReturnsNull() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn(null);
            String result = NetworkAddressUtil.getLocalHostName();
            assertNull(result, "Null host name should be propagated");
        }
    }

//     @Test
//     void getLocalHostName_fallbackReturnsMockedValue() throws Exception {
//         // We cannot call the private method directly, but we can replace its
//         // implementation using reflection and a custom ClassLoader trick.
//         // The simplest approach is to invoke the private method via reflection
//         // after making it accessible and then temporarily set a field that the
//         // method reads.  Unfortunately the real implementation does not expose
//         // such a hook, so we instead use a spy on the static class and stub the
//         // private method using the inline mock maker (available in Mockito 3+).
//         // Mock InetAddress#getLocalHost() to throw, forcing the fallback.
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
//             MockedStatic<NetworkAddressUtil> utilMock = mockStatic(NetworkAddressUtil.class, CALLS_REAL_METHODS)) {
//             inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
//             // Use reflection to obtain the private method handle
//             Method fallback = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
//             fallback.setAccessible(true);
//             // Stub the private method – the lambda is executed when the method is
//             // invoked inside the class under test.
//             utilMock.when(() -> {
//                 try {
//                     return (String) fallback.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn("fallback-hostname");
//             String result = NetworkAddressUtil.getLocalHostName();
//             assertEquals("fallback-hostname", result);
//         }
//     }

    @Test
    void getLocalHostName_propagatesUnknownHostExceptionFromFallback() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            // Primary call fails
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // The fallback (private) ultimately calls InetAddress#getLocalHost()
            // again – we keep the same behaviour so it throws again.
            // No additional mocking is required; the second call will also
            // throw UnknownHostException, which must propagate.
            assertThrows(UnknownHostException.class, NetworkAddressUtil::getLocalHostName, "UnknownHostException from fallback should be propagated");
        }
    }

    @Test
    void getLocalHostName_propagatesSocketExceptionFromFallback() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class);
            MockedStatic<NetworkInterface> netIfMock = mockStatic(NetworkInterface.class)) {
            // Force primary path to fail
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // The fallback enumerates network interfaces; we force it to throw
            netIfMock.when(NetworkInterface::getNetworkInterfaces).thenThrow(new SocketException());
            // The SocketException should bubble up
            assertThrows(SocketException.class, NetworkAddressUtil::getLocalHostName, "SocketException from fallback should be propagated");
        }
    }

    @Test
    void getLocalHostName_propagatesRuntimeExceptionFromInetAddress() {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("SECURITY"));
            assertThrows(SecurityException.class, NetworkAddressUtil::getLocalHostName, "RuntimeException from InetAddress#getLocalHost should propagate");
        }
    }

    @Test
    void getLocalHostName_propagatesRuntimeExceptionFromGetHostName() {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenThrow(new SecurityException("SECURITY"));
            assertThrows(SecurityException.class, NetworkAddressUtil::getLocalHostName, "RuntimeException from InetAddress#getHostName should propagate");
        }
    }

    @Test
    void getLocalHostName_propagatesRuntimeExceptionFromFallback() throws Exception {
        // Verify that a RuntimeException thrown from the fallback propagates.
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // The fallback ultimately calls NetworkInterface#getNetworkInterfaces().
            // We force that call to throw a RuntimeException.
            try (MockedStatic<NetworkInterface> netIfMock = mockStatic(NetworkInterface.class)) {
                netIfMock.when(NetworkInterface::getNetworkInterfaces).thenThrow(new IllegalStateException("illegal state"));
                assertThrows(IllegalStateException.class, NetworkAddressUtil::getLocalHostName, "RuntimeException from fallback should propagate");
            }
        }
    }

    @Test
    void getLocalHostName_throwsNullPointerExceptionWhenInetAddressIsNull() {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenReturn(null);
            assertThrows(NullPointerException.class, NetworkAddressUtil::getLocalHostName, "Calling getHostName() on a null InetAddress should throw NPE");
        }
    }

    @Test
    void getLocalHostName_propagatesSecurityExceptionFromGetHostName() {
        // Re‑use the test from #9 – identical behaviour
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenThrow(new SecurityException("SECURITY"));
            assertThrows(SecurityException.class, NetworkAddressUtil::getLocalHostName, "SecurityException from getHostName should propagate");
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successCases")
    void getLocalHostName_variousPrimaryResults(String mockedReturn, String expected, String description) throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            InetAddress mockedAddress = mock(InetAddress.class);
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockedAddress);
            when(mockedAddress.getHostName()).thenReturn(mockedReturn);
            String result = NetworkAddressUtil.getLocalHostName();
            assertEquals(expected, result);
        }
    }

    /**
     * Verifies that the fallback path is exercised and returns a non‑null,
     * non‑empty string. We cannot directly stub the private fallback method,
     * so we simply trigger the fallback and assert the contract.
     */
    @Test
    void getLocalHostName_fallbackReturnsNonEmptyValue() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            // Force the primary lookup to fail
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
            // The fallback should produce a usable hostname
            String result = NetworkAddressUtil.getLocalHostName();
            assertNotNull(result, "Fallback must not return null");
            assertFalse(result.isEmpty(), "Fallback must not return an empty string");
        }
    }
}
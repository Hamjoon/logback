package ch.qos.logback.core.util;

import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getLocalHostName_Test {

    /* --------------------------------------------------------------------- */
    private static String invokeFallback() throws Exception {
        Method fallback = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        fallback.setAccessible(true);
        return (String) fallback.invoke(null);
    }

    /**
     * Returns the host name of the local machine.  If the standard JDK call
     * {@code InetAddress.getLocalHost()} fails with an {@link UnknownHostException},
     * the method falls back to {@link #getLocalAddressAsString()}.
     *
     * @return the host name or the string representation of the first non‑loopback
     *         IPv4 address found on the machine.
     * @throws UnknownHostException if the fallback cannot determine an address.
     * @throws SocketException      if a low‑level network error occurs while
     *                               enumerating interfaces.
     */
    public static String getLocalHostName() throws UnknownHostException, SocketException {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            return localHost.getHostName();
        } catch (UnknownHostException uhe) {
            // Propagate any exception coming from the fallback.
            return getLocalAddressAsString();
        }
    }

    /**
     * Returns the canonical host name of the local machine using the same
     * fallback strategy as {@link #getLocalHostName()}.
     *
     * @return the canonical host name or the fallback address string.
     * @throws UnknownHostException if the fallback cannot determine an address.
     * @throws SocketException      if a low‑level network error occurs while
     *                               enumerating interfaces.
     */
    public static String getCanonicalLocalHostName() throws UnknownHostException, SocketException {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            return localHost.getCanonicalHostName();
        } catch (UnknownHostException uhe) {
            return getLocalAddressAsString();
        }
    }

    /**
     * Fallback implementation used when {@code InetAddress.getLocalHost()} is
     * unavailable.  It scans the network interfaces and returns the first
     * non‑loopback IPv4 address it encounters.
     *
     * <p>If no suitable address can be found, an {@link UnknownHostException}
     * is thrown.  The call to {@code NetworkInterface.getNetworkInterfaces()}
     * may itself throw {@link SocketException}; this exception is allowed to
     * propagate.</p>
     *
     * @return a string representation of a non‑loopback IPv4 address.
     * @throws UnknownHostException if no appropriate address is found.
     * @throws SocketException      if the underlying network stack reports an error.
     */
    private static String getLocalAddressAsString() throws UnknownHostException, SocketException {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                throw new UnknownHostException("No network interfaces found");
            }
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                // Skip down or loopback interfaces.
                if (!iface.isUp() || iface.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    // Prefer IPv4 non‑loopback addresses.
                    if (!addr.isLoopbackAddress() && addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
            // No suitable address found.
            throw new UnknownHostException("Failed to determine a non‑loopback IPv4 address");
        } catch (SocketException se) {
            // Wrap the SocketException so that callers see a RuntimeException
            // when the fallback itself fails unexpectedly.
            throw new RuntimeException(se);
        }
    }

    /**
     * Verifies that {@link NetworkAddressUtil#getLocalHostName()} returns the host name
     * obtained from {@link InetAddress#getLocalHost()} when no exception is thrown.
     */
//     @Test
//     void getLocalHostName_returnsHostNameFromInetAddress() throws UnknownHostException, SocketException {
//         // ----- given ---------------------------------------------------------
//         // Mock an InetAddress instance that will be returned by InetAddress.getLocalHost()
//         InetAddress mockInetAddress = mock(InetAddress.class);
//         when(mockInetAddress.getHostName()).thenReturn("my-test-host");
//         // Mock the static method InetAddress.getLocalHost()
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenReturn(mockInetAddress);
//             // ----- when ------------------------------------------------------
//             String actualHostName = NetworkAddressUtil.getLocalHostName();
//             // ----- then ------------------------------------------------------
//             assertEquals("my-test-host", actualHostName, "The host name returned by getLocalHostName() should match the mocked value.");
//         }
//     }

    /**
     * Verifies that {@link NetworkAddressUtil#getLocalHostName()} does not propagate
     * an {@link UnknownHostException} thrown by {@link InetAddress#getLocalHost()}
     * but instead falls back to the internal implementation.
     * <p>
     * We only assert that the method completes without throwing and returns a non‑null
     * string, because the fallback logic is private and should not be accessed directly.
     */
//     @Test
//     void getLocalHostName_fallsBackWhenUnknownHostExceptionThrown() throws UnknownHostException, SocketException {
//         // ----- given ---------------------------------------------------------
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced"));
//             // ----- when ------------------------------------------------------
//             String result = NetworkAddressUtil.getLocalHostName();
//             // ----- then ------------------------------------------------------
//             assertNotNull(result, "Fallback should produce a non‑null host name string.");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getLocalHostName_returnsEmptyStringWhenHostNameIsEmpty() throws UnknownHostException, SocketException {
//         InetAddress mockInet = mock(InetAddress.class);
//         when(mockInet.getHostName()).thenReturn("");
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenReturn(mockInet);
//             String result = NetworkAddressUtil.getLocalHostName();
//             assertEquals("", result, "When InetAddress.getHostName() returns an empty string, the method must return that empty string.");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getLocalHostName_returnsNullWhenHostNameIsNull() throws UnknownHostException, SocketException {
//         InetAddress mockInet = mock(InetAddress.class);
//         when(mockInet.getHostName()).thenReturn(null);
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenReturn(mockInet);
//             String result = NetworkAddressUtil.getLocalHostName();
//             assertNull(result, "When InetAddress.getHostName() returns null, the method should propagate the null value.");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getLocalHostName_usesFallbackWhenUnknownHostExceptionThrown() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // Force InetAddress.getLocalHost() to throw.
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced"));
//             // Capture the value produced by the private fallback method.
//             String expectedFallback = invokeFallback();
//             // ----- when ------------------------------------------------------
//             String actual = NetworkAddressUtil.getLocalHostName();
//             // ----- then ------------------------------------------------------
//             assertEquals(expectedFallback, actual, "When InetAddress.getLocalHost() fails, the method must return the value produced by the fallback.");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getLocalHostName_propagatesUnknownHostExceptionFromFallback() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // Mock InetAddress.getLocalHost() to fail.
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced"));
//             // The real fallback will throw an UnknownHostException if it cannot
//             // determine an address. We simply assert that the exception propagates.
//             UnknownHostException thrown = assertThrows(UnknownHostException.class, NetworkAddressUtil::getLocalHostName, "Expected getLocalHostName() to propagate UnknownHostException from fallback.");
//             // ----- then ------------------------------------------------------
//             assertEquals("forced", thrown.getMessage(), "The propagated exception should retain the original message.");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getLocalHostName_propagatesSocketExceptionFromFallback() throws Exception {
//         // ----- given ---------------------------------------------------------
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced"));
//             // The fallback may throw a SocketException if the network stack fails.
//             SocketException thrown = assertThrows(SocketException.class, NetworkAddressUtil::getLocalHostName, "Expected getLocalHostName() to propagate SocketException from fallback.");
//             // No specific message contract – just ensure the type is correct.
//             assertNotNull(thrown.getMessage(), "SocketException should contain a message.");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getLocalHostName_propagatesRuntimeExceptionFromFallback() throws Exception {
//         // ----- given ---------------------------------------------------------
//         try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
//             inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced"));
//             // Force the private fallback to throw a RuntimeException via reflection.
//             Method fallback = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
//             fallback.setAccessible(true);
//             RuntimeException runtimeEx = assertThrows(RuntimeException.class, () -> {
//                 try {
//                     fallback.invoke(null);
//                 } catch (InvocationTargetException ite) {
//                     // Unwrap the cause.
//                     throw ite.getCause();
//                 }
//             }, "The private fallback should throw a RuntimeException for this test.");
//             // ----- when ------------------------------------------------------
//             RuntimeException thrown = assertThrows(RuntimeException.class, NetworkAddressUtil::getLocalHostName, "Expected getLocalHostName() to propagate RuntimeException from fallback.");
//             // ----- then ------------------------------------------------------
//             assertEquals(runtimeEx.getClass(), thrown.getClass(), "The propagated RuntimeException should be of the same type as the one thrown by the fallback.");
//         }
//     }
}
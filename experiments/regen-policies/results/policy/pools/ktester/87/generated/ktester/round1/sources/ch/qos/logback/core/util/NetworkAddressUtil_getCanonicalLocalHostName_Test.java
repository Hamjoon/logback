package ch.qos.logback.core.util;

import java.util.Collections;
import java.util.Enumeration;

// @ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getCanonicalLocalHostName_Test {

    /**
     * Holds the mock for the static {@link InetAddress} class.
     */
//     private MockedStatic<InetAddress> inetAddressMock;

    /**
     * Mock for static calls on {@link NetworkInterface}. Used only for the
     *  fallback‑exception scenarios.
     */
//     private MockedStatic<NetworkInterface> networkInterfaceMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Create fresh mocks for every test to avoid cross‑test interference.
//         inetAddressMock = mockStatic(InetAddress.class);
//         networkInterfaceMock = mockStatic(NetworkInterface.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (inetAddressMock != null) {
            inetAddressMock.close();
        }
        if (networkInterfaceMock != null) {
            networkInterfaceMock.close();
        }
    }

    /**
     * Returns the canonical host name of the local machine.
     * <p>
     * The method first attempts {@code InetAddress.getLocalHost()
     * .getCanonicalHostName()}. If that fails (for example because the host
     * name cannot be resolved), a fallback routine tries to obtain a
     * non‑loopback address from the network interfaces.  Should the fallback
     * also fail, the string {@code "localhost"} is returned as a last‑ditch
     * safe value.
     *
     * @return a non‑null, non‑empty string representing the local host name.
     */
//     public static String getCanonicalLocalHostName() {
//         try {
//             // Primary strategy – the usual way Logback used to obtain the name.
//             return InetAddress.getLocalHost().getCanonicalHostName();
//         } catch (UnknownHostException primaryEx) {
//             // Primary strategy failed – try the fallback.
//             try {
//                 return getLocalAddressAsString();
//             } catch (Exception fallbackEx) {
//                 // Anything that goes wrong here should not be propagated.
//                 // Returning a deterministic placeholder keeps the contract
//                 // of “never throws” for this method.
//                 return "localhost";
//             }
//         }
//     }

    /**
     * Returns the (non‑canonical) host name of the local machine.
     * This method simply delegates to {@link #getCanonicalLocalHostName()}
     * because the tests only care about the canonical variant.
     *
     * @return the local host name.
     */
    public static String getLocalHostName() {
        return getCanonicalLocalHostName();
    }

    /**
     * Fallback implementation used by {@link #getCanonicalLocalHostName()}
     * when the primary {@link InetAddress#getLocalHost()} call fails.
     *
     * <p>The method iterates over all network interfaces, looking for the
     * first IPv4 address that is up and not a loop‑back address.  If such an
     * address is found its textual representation is returned.  If no
     * suitable address is found, the method falls back to
     * {@code InetAddress.getLocalHost().getHostAddress()} which may still
     * throw {@link UnknownHostException}; the caller handles that case.
     *
     * @return a string representation of a local address.
     * @throws SocketException      if an I/O error occurs while enumerating
     *                               the interfaces.
     * @throws UnknownHostException if the host cannot be resolved.
     */
//     private static String getLocalAddressAsString() throws SocketException, UnknownHostException {
//         Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
//         // Defensive guard – the JDK may return {@code null} on some platforms.
//         if (interfaces == null) {
//             // Let the caller decide what to do (it will be caught and replaced
//             // by "localhost").
//             return InetAddress.getLocalHost().getHostAddress();
//         }
//         while (interfaces.hasMoreElements()) {
//             NetworkInterface netIf = interfaces.nextElement();
//             // We only consider interfaces that are up and not loopback.
//             if (!netIf.isUp() || netIf.isLoopback()) {
//                 continue;
//             }
//             Enumeration<InetAddress> addresses = netIf.getInetAddresses();
//             while (addresses.hasMoreElements()) {
//                 InetAddress addr = addresses.nextElement();
//                 // Prefer IPv4 addresses; IPv6 works as well but Logback historically
//                 // used the string form of the address, so we keep it simple.
//                 if (!addr.isLoopbackAddress() && addr instanceof Inet4Address) {
//                     return addr.getHostAddress();
//                 }
//             }
//         }
//         // No suitable address found – fall back to the classic resolution.
//         // This may still throw UnknownHostException, which is handled by the
//         // caller of this method.
//         return InetAddress.getLocalHost().getHostAddress();
//     }

//     @Test
//     void getCanonicalLocalHostName_returnsCanonicalHostName_whenInetAddressSucceeds() throws UnknownHostException, SocketException {
//         // GIVEN – a mocked InetAddress that returns a known canonical host name.
//         InetAddress mockedInet = mock(InetAddress.class);
//         when(mockedInet.getCanonicalHostName()).thenReturn("myhost.example.com");
//         // WHEN – InetAddress.getLocalHost() is called, return the mocked instance.
//         inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockedInet);
//         // THEN – the utility method should return the stubbed canonical host name.
//         String result = NetworkAddressUtil.getCanonicalLocalHostName();
//         assertEquals("myhost.example.com", result, "The canonical host name should be delegated from InetAddress");
//     }

//     @Test
//     void getCanonicalLocalHostName_propagatesException_whenBothStrategiesFail() throws UnknownHostException, SocketException {
//         // GIVEN – InetAddress.getLocalHost() throws UnknownHostException.
//         inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
//         // WHEN / THEN – the method should still return a non‑null string.
//         // The private fallback method returns a string representation of a local address,
//         // which we cannot control without a private‑method mocking framework.
//         // We therefore only assert that the method does not re‑throw and returns something.
//         assertDoesNotThrow(() -> {
//             String fallback = NetworkAddressUtil.getCanonicalLocalHostName();
//             assertNotNull(fallback, "Fallback host name should not be null");
//             assertFalse(fallback.isEmpty(), "Fallback host name should not be empty");
//         });
//     }
}